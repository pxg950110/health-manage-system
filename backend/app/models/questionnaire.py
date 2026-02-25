from sqlalchemy import Column, Integer, String, Text, JSON, DateTime, ForeignKey
from sqlalchemy.sql import func
from sqlalchemy.orm import relationship
from ..core.database import Base


class QuestionnaireTemplate(Base):
    __tablename__ = "questionnaire_templates"

    id = Column(Integer, primary_key=True, index=True)
    title = Column(String(200), nullable=False)
    description = Column(Text)
    disease_type = Column(String(100), index=True)
    questions = Column(JSON, nullable=False)  # Store questions as JSON
    is_active = Column(Integer, default=1)
    created_by = Column(Integer, ForeignKey("users.id"))
    created_at = Column(DateTime(timezone=True), server_default=func.now())
    updated_at = Column(DateTime(timezone=True), onupdate=func.now())

    # Relationships
    user_questionnaires = relationship("UserQuestionnaire", back_populates="template")


class UserQuestionnaire(Base):
    __tablename__ = "user_questionnaires"

    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    template_id = Column(Integer, ForeignKey("questionnaire_templates.id"), nullable=False)
    answers = Column(JSON, nullable=False)  # Store answers as JSON
    status = Column(String(20), default="pending")  # pending, in_progress, completed
    ai_analysis = Column(JSON)  # Store AI analysis results
    completed_at = Column(DateTime(timezone=True))
    created_at = Column(DateTime(timezone=True), server_default=func.now())
    updated_at = Column(DateTime(timezone=True), onupdate=func.now())

    # Relationships
    user = relationship("User", foreign_keys=[user_id])
    template = relationship("QuestionnaireTemplate", back_populates="user_questionnaires")
