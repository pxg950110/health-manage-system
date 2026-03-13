"""
AI服务配置
"""
from pydantic_settings import BaseSettings
from typing import Optional


class Settings(BaseSettings):
    """应用配置"""

    # 应用配置
    APP_NAME: str = "health-ai-service"
    APP_VERSION: str = "1.0.0"
    DEBUG: bool = False

    # 服务器配置
    HOST: str = "0.0.0.0"
    PORT: int = 9105

    # 智谱AI API配置
    ZHIPUAI_API_KEY: str = ""

    # 模型配置
    DEFAULT_MODEL: str = "glm-4-flash"
    MAX_TOKENS: int = 8192
    TEMPERATURE: float = 0.3

    # 超时配置
    REQUEST_TIMEOUT: int = 60

    # 对话配置
    MAX_MESSAGES_PER_SESSION: int = 50
    SESSION_TIMEOUT_HOURS: int = 24
    MAX_CONTEXT_LENGTH: int = 8000

    # 缓存配置
    CACHE_MAX_SIZE: int = 1000
    CACHE_DEFAULT_TTL: int = 3600

    # 速率限制配置
    RATE_LIMIT_DEFAULT: int = 100
    RATE_LIMIT_WINDOW: int = 60

    # 队列配置
    QUEUE_MAX_SIZE: int = 500

    # Nacos配置
    NACOS_SERVER_ADDRESSES: str = "localhost:30848"
    NACOS_NAMESPACE: str = "dev"
    NACOS_USERNAME: str = "nacos"
    NACOS_PASSWORD: str = "fGEhhdnFdh"
    NACOS_GROUP: str = "DEFAULT_GROUP"
    ENABLE_NACOS: bool = True

    class Config:
        env_file = ".env"
        case_sensitive = True

settings = Settings()
