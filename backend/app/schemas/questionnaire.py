from pydantic import BaseModel
from datetime import datetime
from typing import List, Optional, Dict, Any


class QuestionnaireTemplateCreate(BaseModel):
    title: str
    description: Optional[str] = None
    disease_type: Optional[str] = None
    questions: List[Dict[str, Any]]


class QuestionnaireTemplateResponse(BaseModel):
    id: int
    title: str
    description: Optional[str]
    disease_type: Optional[str]
    questions: List[Dict[str, Any]]
    is_active: bool
    created_at: datetime

    class Config:
        from_attributes = True


class UserQuestionnaireCreate(BaseModel):
    template_id: int
    answers: Dict[str, Any]


class UserQuestionnaireResponse(BaseModel):
    id: int
    user_id: int
    template_id: int
    answers: Dict[str, Any]
    status: str
    ai_analysis: Optional[Dict[str, Any]]
    completed_at: Optional[datetime]
    created_at: datetime

    class Config:
        from_attributes = True
