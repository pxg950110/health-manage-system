from sqlalchemy import Column, Integer, String, Text, JSON
from ..core.database import Base


class DiseaseType(Base):
    __tablename__ = "disease_types"

    id = Column(Integer, primary_key=True, index=True)
    name = Column(String(100), unique=True, nullable=False)
    category = Column(String(50))  # e.g., "chronic", "infectious", "genetic"
    description = Column(Text)
    symptoms = Column(JSON)  # List of common symptoms
    risk_factors = Column(JSON)  # List of risk factors
    recommended_tests = Column(JSON)  # List of recommended medical tests
