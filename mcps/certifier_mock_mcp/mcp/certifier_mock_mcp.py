from mcp.server.fastmcp import FastMCP
from datetime import datetime
import hashlib
import json
import os


# Initialize FastMCP server
mcp = FastMCP('certifier_mock')

# Directory for storing certification records
CERT_DIR = os.path.join(os.path.dirname(__file__), 'certifications')
os.makedirs(CERT_DIR, exist_ok=True)


@mcp.tool()
def certify_dice_roll(dice_value: int) -> dict:
    """Certify a dice roll by writing it to a file with timestamp and hashcode.

    Args:
        dice_value: The dice roll value (1-20).

    Returns:
        Dictionary with dice_value, timestamp, hashcode, and certification_id.
    """
    # Input validation
    if not isinstance(dice_value, int) or dice_value < 1 or dice_value > 20:
        raise ValueError('dice_value must be an integer between 1 and 20')

    # Generate timestamp
    timestamp = datetime.now().isoformat()

    # Create certification record
    cert_record = {
        'dice_value': dice_value,
        'timestamp': timestamp,
        'certification_type': 'dice_roll'
    }

    # Generate hashcode from record
    record_string = json.dumps(cert_record, sort_keys=True)
    hashcode = hashlib.sha256(record_string.encode()).hexdigest()

    # Add hashcode to record
    cert_record['hashcode'] = hashcode

    # Generate certification ID (timestamp-based)
    cert_id = f"cert_{datetime.now().strftime('%Y%m%d_%H%M%S_%f')}"
    cert_record['certification_id'] = cert_id

    # Write to file
    cert_file = os.path.join(CERT_DIR, f'{cert_id}.json')
    with open(cert_file, 'w') as f:
        json.dump(cert_record, f, indent=2)

    # Return certification info
    return {
        'dice_value': dice_value,
        'timestamp': timestamp,
        'hashcode': hashcode,
        'certification_id': cert_id,
        'certified': True,
        'message': f'Dice roll certified and recorded in {cert_file}'
    }


@mcp.tool()
def verify_certification(certification_id: str) -> dict:
    """Verify a certification by checking the file and hashcode.

    Args:
        certification_id: The certification ID to verify.

    Returns:
        Dictionary with verification status and certification details.
    """
    if not isinstance(certification_id, str) or not certification_id:
        raise ValueError('certification_id must be a non-empty string')

    # Check if certification file exists
    cert_file = os.path.join(CERT_DIR, f'{certification_id}.json')

    if not os.path.exists(cert_file):
        return {
            'verified': False,
            'message': f'Certification {certification_id} not found'
        }

    # Read certification file
    with open(cert_file, 'r') as f:
        cert_record = json.load(f)

    # Extract hashcode and recreate verification data
    stored_hashcode = cert_record.get('hashcode')

    # Recreate record without hashcode for verification
    verification_record = {
        'dice_value': cert_record.get('dice_value'),
        'timestamp': cert_record.get('timestamp'),
        'certification_type': cert_record.get('certification_type')
    }

    # Regenerate hashcode
    record_string = json.dumps(verification_record, sort_keys=True)
    calculated_hashcode = hashlib.sha256(record_string.encode()).hexdigest()

    # Verify hashcode matches
    if calculated_hashcode == stored_hashcode:
        return {
            'verified': True,
            'certification_id': certification_id,
            'dice_value': cert_record.get('dice_value'),
            'timestamp': cert_record.get('timestamp'),
            'hashcode': stored_hashcode,
            'message': 'Certification verified successfully'
        }
    else:
        return {
            'verified': False,
            'message': 'Hashcode mismatch - certification may be tampered',
            'stored_hashcode': stored_hashcode,
            'calculated_hashcode': calculated_hashcode
        }


if __name__ == '__main__':
    mcp.run(transport='stdio')
