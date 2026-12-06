from dataclasses import dataclass
import os


@dataclass(frozen=True)
class InvalidCredentials:
    invalid_email: str = "not-a-real-user@example.invalid"
    invalid_password: str = "DefinitelyInvalid!123"
    malformed_email: str = "invalid-email-format"


def valid_credentials():
    email = os.getenv("VWO_VALID_EMAIL")
    password = os.getenv("VWO_VALID_PASSWORD")
    if not email or not password:
        return None
    return email, password
