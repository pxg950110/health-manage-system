from pydantic import BaseModel
from datetime import datetime
from typing import Dict, Any, Optional


class HealthRecordCreate(BaseModel):
    data_type: str
    data: Dict[str, Any]
    source: Optional[str] = "manual"


class HealthRecordResponse(BaseModel):
    id: int
    user_id: int
    data_type: str
    data: Dict[str, Any]
    source: Optional[str]
    ai_analyzed: bool
    recorded_at: datetime
    created_at: datetime

    class Config:
        from_attributes = True
