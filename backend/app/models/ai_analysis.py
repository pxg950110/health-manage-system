from sqlalchemy import Column, Integer, String, Text, JSON, Float, DateTime, ForeignKey
from sqlalchemy.sql import func
from ..core.database import Base


class AIAnalysis(Base):
    __tablename__ = "ai_analyses"

    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    analysis_type = Column(String(50), nullable=False)  # e.g., "risk_assessment", "diagnosis_suggestion"
    input_data = Column(JSON)  # The data that was analyzed
    result = Column(JSON, nullable=False)  # Analysis results
    confidence_score = Column(Float)  # AI confidence level (0-1)
    model_used = Column(String(50))  # e.g., "claude-3-opus"
    recommendations = Column(JSON)  # AI-generated recommendations
    created_at = Column(DateTime(timezone=True), server_default=func.now())
