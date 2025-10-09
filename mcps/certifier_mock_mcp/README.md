# Certifier Mock MCP Server

A Model Context Protocol (MCP) server that certifies dice rolls with timestamp and cryptographic hashcode.

## Features

This MCP server provides certification tools for dice rolls:

- **certify_dice_roll**: Records dice roll with timestamp and SHA-256 hashcode
- **verify_certification**: Verifies a certification by checking hashcode integrity

## Certification Process

1. Dice roll value is provided (1-20)
2. Timestamp is generated
3. Record is created: {dice_value, timestamp, certification_type}
4. SHA-256 hashcode is calculated from record
5. Full record with hashcode is written to JSON file
6. Returns: dice_value, timestamp, hashcode, certification_id

## Installation

```bash
cd mcp
pip install -e .
```

## Usage

```bash
python certifier_mock_mcp.py
```

## Tools

### certify_dice_roll(dice_value: int) -> dict

Certify a dice roll and store it permanently.

**Parameters:**
- `dice_value`: Dice roll result (1-20)

**Returns:** Certification details with hashcode

**Example:**
```python
certify_dice_roll(15)
# Returns: {
#   'dice_value': 15,
#   'timestamp': '2025-10-06T14:30:45.123456',
#   'hashcode': 'a1b2c3d4...',
#   'certification_id': 'cert_20251006_143045_123456',
#   'certified': True
# }
```

### verify_certification(certification_id: str) -> dict

Verify a certification by checking file and hashcode.

**Parameters:**
- `certification_id`: ID from certification

**Returns:** Verification status

**Example:**
```python
verify_certification('cert_20251006_143045_123456')
# Returns: {
#   'verified': True,
#   'dice_value': 15,
#   'timestamp': '2025-10-06T14:30:45.123456',
#   'hashcode': 'a1b2c3d4...'
# }
```

## Storage

Certifications are stored in `certifications/` directory as JSON files:
- Filename: `{certification_id}.json`
- Content: Full certification record with hashcode

## Security

- SHA-256 hashcode ensures data integrity
- Timestamp prevents backdating
- File-based storage provides audit trail
- Hashcode verification detects tampering

## Requirements

- Python >= 3.13
- mcp >= 1.5.0
