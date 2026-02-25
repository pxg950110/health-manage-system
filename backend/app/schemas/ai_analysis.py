from pydantic import BaseModel
from datetime import datetime
from typing import Dict, Any, Optional


class AIAnalysisRequest(BaseModel):
    analysis_type: str
    input_data: Dict[str, Any]


class AIAnalysisResponse(BaseModel):
    id: int
    user_id: int
    analysis_type: str
    input_data: Optional[Dict[str, Any]]
    result: Dict[str, Any]
    confidence_score: Optional[float]
    model_used: Optional[str]
    recommendations: Optional[Dict[str, Any]]
    created_at: datetime

    class Config:
        from_attributes = True


class QuestionnaireGenerateRequest(BaseModel):
    disease_type: str
    focus_areas: Optional[list] = None


class QuestionnaireGenerateResponse(BaseModel):
    title: str
    description: str
    disease_type: str
    questions: list
