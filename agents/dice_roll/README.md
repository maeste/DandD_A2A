# D20 Dice Roll Agent

A specialized A2A agent that provides certified random dice rolls without using an LLM. This agent generates cryptographically random d20 rolls (1-20) and certifies them using SHA-256 hashing with timestamp and file-based audit trail.

## Features

- **Pure Random Dice Rolling**: Uses Java's `SecureRandom` for cryptographically strong randomness
- **No LLM Required**: Direct execution path without AI inference for instant responses
- **Cryptographic Certification**: SHA-256 hash-based certification with timestamp
- **Audit Trail**: All dice rolls stored in JSON files with certification metadata
- **A2A Protocol**: Fully compliant with A2A v0.3.0 specification

## Architecture

### Components

1. **DiceRollService**: Pure Java service generating random d20 rolls (1-20)
2. **CertifierClient**: Interface to certifier_mock MCP server for roll certification
3. **DiceRollAgent**: A2A agent interface (minimal - no LLM involved)
4. **DiceRollAgentExecutorProducer**: Direct execution without AI inference
5. **DiceRollAgentCardProducer**: A2A agent card with single "Roll D20 Dice" skill

### MCP Integration

**certifier_mock_mcp**: Python-based MCP server that:
- Accepts dice roll values
- Generates SHA-256 hash of (value, timestamp, type)
- Stores certification in JSON file: `certifications/cert_YYYYMMDD_HHMMSS_uuuuuu.json`
- Returns certification metadata: dice_value, timestamp, hashcode, certification_id

## Configuration

### Port
- HTTP: `10007`

### MCP Servers
- `certifier_mock`: Dice roll certification service

## Running the Agent

### Prerequisites
- Java 21+
- Maven 3.9+
- Python 3.12+ with uv package manager
- certifier_mock_mcp agent installed

### Start the Agent
```bash
cd agents/dice_roll
mvn quarkus:dev
```

The agent will start on http://localhost:10007

## API

### Agent Card
```bash
curl http://localhost:10007/.well-known/agent.json
```

### Skill: Roll D20 Dice

**Description**: Roll a 20-sided dice (d20) and certify the result. Generates random number 1-20, creates timestamp, calculates SHA-256 hashcode, and stores certification.

**Input**: Any request to roll dice (e.g., "Roll the dice", "Roll d20")

**Output**: JSON with:
- `dice_value`: Random number 1-20
- `timestamp`: ISO 8601 timestamp
- `hashcode`: SHA-256 hash for verification
- `certification_id`: Unique certification identifier

**Example Response**:
```json
{
  "dice_value": 14,
  "timestamp": "2025-10-06T15:30:45.123456",
  "hashcode": "a3f8d9c2e1b4567890abcdef1234567890abcdef1234567890abcdef12345678",
  "certification_id": "cert_20251006_153045_123456"
}
```

## Implementation Details

### No LLM Path
Unlike other agents, the dice roll agent bypasses LLM entirely:

1. User requests dice roll
2. Executor directly calls `DiceRollService.rollD20()`
3. Result sent to `CertifierClient.certifyDiceRoll(value)`
4. Formatted response returned immediately
5. Task completed without AI inference

This ensures:
- **Instant responses**: No LLM latency
- **True randomness**: SecureRandom not influenced by AI
- **Predictable behavior**: Deterministic execution flow
- **Cost efficiency**: No API calls to LLM providers

### Certification Storage

Each roll creates a JSON file in `certifier_mock_mcp/certifications/`:

```json
{
  "dice_value": 14,
  "timestamp": "2025-10-06T15:30:45.123456",
  "certification_type": "dice_roll",
  "hashcode": "a3f8d9c2e1b4567890abcdef1234567890abcdef1234567890abcdef12345678",
  "certification_id": "cert_20251006_153045_123456"
}
```

### Verification

To verify a dice roll:
1. Retrieve certification file by certification_id
2. Extract dice_value, timestamp, certification_type
3. Recreate JSON: `{"certification_type": "dice_roll", "dice_value": X, "timestamp": "..."}`
4. Compute SHA-256 hash of sorted JSON string
5. Compare with stored hashcode

## Testing

### Unit Tests
```bash
mvn test
```

### Integration Tests
```bash
mvn verify
```

### Manual Testing
```bash
# Start the agent
mvn quarkus:dev

# In another terminal, send A2A task request
curl -X POST http://localhost:10007/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "input": "Roll the dice",
    "metadata": {
      "skill_id": "roll_dice"
    }
  }'
```

## Use Cases

This agent can be used by:

1. **Game Coordinator**: Request dice rolls for combat, skill checks, etc.
2. **Combat Agents**: Request attack/defense dice rolls during battles
3. **Healer Agents**: Request dice rolls for healing amounts
4. **Wizard Agents**: Request dice rolls for spell damage/effects

All rolls are certified and auditable for game fairness verification.

## Security Considerations

- **SecureRandom**: Uses cryptographically strong random number generation
- **SHA-256**: Industry-standard hash function for certification
- **Immutable Audit Trail**: JSON files provide tamper-evident history
- **No AI Bias**: Pure randomness not influenced by LLM patterns

## Future Enhancements

Potential improvements:
- Support for different dice types (d4, d6, d8, d10, d12, d100)
- Batch dice rolling (e.g., "roll 3d6")
- Dice roll statistics and analytics
- Integration with blockchain for distributed verification
- Real-time dice roll streaming via WebSocket
