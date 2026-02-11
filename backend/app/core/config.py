from pydantic_settings import BaseSettings
from typing import Optional
import os
from pathlib import Path

# Get the project root directory
BASE_DIR = Path(__file__).resolve().parent.parent.parent


class Settings(BaseSettings):
    # Database - default to SQLite for local development
    DATABASE_URL: str = f"sqlite:///{BASE_DIR}/health_system.db"

    # API
    API_V1_STR: str = "/api/v1"
    PROJECT_NAME: str = "Health Management System"

    # Security
    SECRET_KEY: str = "health-system-secret-key-2024"
    ALGORITHM: str = "HS256"
    ACCESS_TOKEN_EXPIRE_MINUTES: int = 30
    REFRESH_TOKEN_EXPIRE_DAYS: int = 7

    # CORS
    BACKEND_CORS_ORIGINS: list = ["http://localhost:3000", "http://localhost:5173"]

    # Anthropic Claude API
    ANTHROPIC_API_KEY: str = "84bdae8d7d0044dfaa17a915ba4da223.djeustiJmS2PaoEi"

    class Config:
        env_file = str(BASE_DIR / ".env")
        case_sensitive = True


settings = Settings()

