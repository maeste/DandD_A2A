# D&D Game Coordinator - A2A Host Application

> *⚠️ DISCLAIMER: THIS DEMO IS INTENDED FOR DEMONSTRATION PURPOSES ONLY. IT IS NOT INTENDED FOR USE IN A PRODUCTION ENVIRONMENT.*
> *⚠️ Important: A2A is a work in progress (WIP) thus, in the near future there might be changes that are different from what demonstrated here.*

This sample demonstrates the Agent-to-Agent (A2A) protocol's INPUT_REQUIRED state handling through an interactive D&D combat coordinator. The host agent orchestrates turn-based combat between player characters (warrior, wizard, druid) and enemies, handling multi-turn conversations when agents need dice rolls.

## Overview

**Key A2A Features Demonstrated:**
- Multi-turn conversations using task_id
- INPUT_REQUIRED state detection and handling
- Coordinating multiple specialized agents
- Real-time agent interaction visualization

## Architecture

The application features a D&D combat coordinator that manages turn-based battles:

* **Game Coordinator (Host)** *(Python, Google ADK, A2A Python SDK)*: Orchestrates combat, detects INPUT_REQUIRED state, and coordinates dice rolls with character agents
* **Character Agents** *(Java, Quarkus LangChain4j, A2A Java SDK)*: Combat participants that request dice rolls via INPUT_REQUIRED state
  - **Warrior Agent**: Melee combat specialist (port 10003)
  - **Wizard Agent**: Magic combat specialist (port 10004)
  - **Druid Agent**: Healing and nature magic (port 10005)
  - **Enemy Agent**: Adversary with multiple combat modes (port 10006)
* **Dice Roll Agent** *(Java, Quarkus LangChain4j)*: D20 dice rolling service (port 10007)

## App UI

Web interface showing:
- **Left Panel**: Chat with coordinator (DM input/coordinator responses)
- **Right Panel**: Agent Interactions Log (all A2A exchanges, INPUT_REQUIRED notifications)

## Setup and Deployment

### Prerequisites

Before running the application locally, ensure you have the following installed:

1. **uv**: The Python package management tool. Follow: [https://docs.astral.sh/uv/getting-started/installation/](https://docs.astral.sh/uv/getting-started/installation/)
2. **Python 3.13**: Required for a2a-sdk
3. **Java 17+**: Required for character agents
4. **Maven**: For building Java agents
5. **Google API Key**: For Gemini model access

## 1. Configure Host Agent

```bash
cd host/game_coordinator
cp .env.example .env
```

Edit `.env` and set your Google API key:
```env
GOOGLE_API_KEY="your_google_api_key_here"
```

## 2. Start Character Agents

In separate terminals, start each agent:

**Warrior Agent:**
```bash
cd agents/warrior
cp .env.example .env  # Set QUARKUS_LANGCHAIN4J_AI_GEMINI_API_KEY
mvn quarkus:dev -Dquarkus.http.port=10003
```

**Wizard Agent:**
```bash
cd agents/wizard
cp .env.example .env  # Set QUARKUS_LANGCHAIN4J_AI_GEMINI_API_KEY
mvn quarkus:dev -Dquarkus.http.port=10004
```

**Druid Agent:**
```bash
cd agents/druid
cp .env.example .env  # Set QUARKUS_LANGCHAIN4J_AI_GEMINI_API_KEY
mvn quarkus:dev -Dquarkus.http.port=10005
```

**Enemy Agent:**
```bash
cd agents/enemy
cp .env.example .env  # Set QUARKUS_LANGCHAIN4J_AI_GEMINI_API_KEY
mvn quarkus:dev -Dquarkus.http.port=10006
```

**Dice Roll Agent:**
```bash
cd agents/dice_roll
cp .env.example .env  # Set QUARKUS_LANGCHAIN4J_AI_GEMINI_API_KEY
mvn quarkus:dev -Dquarkus.http.port=10007
```

## 3. Start Game Coordinator (Host Agent)

```bash
cd host/game_coordinator
uv run python __main__.py
```

## 4. Access the UI

Navigate to: **http://localhost:8083**

## 5. Play the Game

### Example DM Input:
```
A fierce goblin warlord blocks your path! The party consists of a brave warrior,
a cunning wizard, and a wise druid. Enemy HP: 250. Begin combat!
```

### Flow:
1. Coordinator initiates combat
2. Enemy agent takes action → may request dice roll (INPUT_REQUIRED)
3. **When you see "Agent needs dice roll"**, provide: `15` (or any 1-20 value)
4. Coordinator sends dice value to agent
5. Agent completes action
6. Player character takes turn (same dice flow)
7. Coordinator asks: "Continue to next turn?"
8. Respond: `yes` or `continue`

### Dice Roll Handling:
When you see:
```
🎲 Agent Needs Dice Roll
Agent Response: I prepare my sword strike...
Status: Waiting for dice roll (1-20)
```

The coordinator will ask: "Please provide dice value (1-20)"

You respond with just a number: `18`

## References
- [A2A Python SDK](https://github.com/google/a2a-python)
- [A2A Java SDK](https://github.com/google/a2a-java)
- [A2A JavaScript SDK](https://github.com/google/a2a-js)

## Disclaimer
Important: The sample code provided is for demonstration purposes and illustrates the
mechanics of the Agent-to-Agent (A2A) protocol. When building production applications,
it is critical to treat any agent operating outside of your direct control as a
potentially untrusted entity.

All data received from an external agent—including but not limited to its AgentCard,
messages, artifacts, and task statuses—should be handled as untrusted input. For
example, a malicious agent could provide an AgentCard containing crafted data in its
fields (e.g., description, name, skills.description). If this data is used without
sanitization to construct prompts for a Large Language Model (LLM), it could expose
your application to prompt injection attacks.  Failure to properly validate and
sanitize this data before use can introduce security vulnerabilities into your
application.

Developers are responsible for implementing appropriate security measures, such as
input validation and secure handling of credentials to protect their systems and users.
