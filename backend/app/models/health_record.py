from sqlalchemy import Column, Integer, String, JSON, DateTime, ForeignKey
from sqlalchemy.sql import func
from ..core.database import Base


class HealthRecord(Base):
    __tablename__ = "health_records"

    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    data_type = Column(String(50), nullable=False)  # e.g., "vital_signs", "symptoms", "lab_results"
    data = Column(JSON, nullable=False)  # Store health data as JSON
    source = Column(String(50))  # e.g., "manual", "ai_collected", "device"
    ai_analyzed = Column(Integer, default=0)  # Whether AI has analyzed this record
    recorded_at = Column(DateTime(timezone=True), server_default=func.now())
    created_at = Column(DateTime(timezone=True), server_default=func.now())
