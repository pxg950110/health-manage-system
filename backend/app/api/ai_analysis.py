from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from typing import Dict, Any

from ..core.database import get_db
from ..models.user import User
from ..models.ai_analysis import AIAnalysis
from ..models.questionnaire import UserQuestionnaire
from ..models.health_record import HealthRecord
from ..schemas.ai_analysis import (
    AIAnalysisRequest,
    AIAnalysisResponse,
    QuestionnaireGenerateRequest,
    QuestionnaireGenerateResponse,
)
from ..services.claude_service import get_claude_service
from .auth import get_current_active_user

router = APIRouter()


@router.post("/generate-questionnaire", response_model=QuestionnaireGenerateResponse)
async def generate_questionnaire(
    request: QuestionnaireGenerateRequest,
    current_user: User = Depends(get_current_active_user)
):
    """Generate a questionnaire using AI based on disease type."""
    try:
        claude_service = get_claude_service()
        questionnaire = claude_service.generate_questionnaire(
            disease_type=request.disease_type,
            focus_areas=request.focus_areas
        )
        return questionnaire
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Failed to generate questionnaire: {str(e)}"
        )


@router.post("/analyze-questionnaire/{questionnaire_id}", response_model=AIAnalysisResponse)
async def analyze_questionnaire(
    questionnaire_id: int,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """Analyze a completed questionnaire using AI."""
    # Get questionnaire
    questionnaire = db.query(UserQuestionnaire).filter(
        UserQuestionnaire.id == questionnaire_id,
        UserQuestionnaire.user_id == current_user.id
    ).first()

    if not questionnaire:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Questionnaire not found"
        )

    # Get template to determine disease type
    template = questionnaire.template
    disease_type = template.disease_type if template else "general"

    try:
        claude_service = get_claude_service()
        analysis_result = claude_service.analyze_questionnaire(
            answers=questionnaire.answers,
            disease_type=disease_type
        )

        # Save analysis to database
        db_analysis = AIAnalysis(
            user_id=current_user.id,
            analysis_type="questionnaire_analysis",
            input_data={"questionnaire_id": questionnaire_id, "answers": questionnaire.answers},
            result=analysis_result,
            confidence_score=analysis_result.get("confidence_score"),
            model_used="claude-3-5-sonnet",
            recommendations={"recommendations": analysis_result.get("recommendations", [])}
        )
        db.add(db_analysis)

        # Update questionnaire with analysis
        questionnaire.ai_analysis = analysis_result
        db.commit()
        db.refresh(db_analysis)

        return db_analysis

    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Failed to analyze questionnaire: {str(e)}"
        )


@router.post("/collect-data")
async def collect_health_data(
    conversation: str,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """Extract structured health data from natural language conversation."""
    try:
        claude_service = get_claude_service()
        extracted_data = claude_service.collect_health_data(conversation)

        # Create health record from extracted data
        extracted = extracted_data.get("extracted_data", {})
        health_record = HealthRecord(
            user_id=current_user.id,
            data_type=extracted_data.get("data_type", "general"),
            data=extracted,
            source="ai_collected",
            ai_analyzed=1
        )
        db.add(health_record)
        db.commit()
        db.refresh(health_record)

        return {
            "health_record": health_record,
            "suggested_questions": extracted_data.get("suggested_questions", [])
        }

    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Failed to collect health data: {str(e)}"
        )


@router.post("/analyze-record/{record_id}", response_model=AIAnalysisResponse)
async def analyze_health_record(
    record_id: int,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """Analyze a health record using AI."""
    # Get health record
    record = db.query(HealthRecord).filter(
        HealthRecord.id == record_id,
        HealthRecord.user_id == current_user.id
    ).first()

    if not record:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Health record not found"
        )

    try:
        claude_service = get_claude_service()
        analysis_result = claude_service.analyze_health_record(
            health_data=record.data,
            data_type=record.data_type
        )

        # Save analysis to database
        db_analysis = AIAnalysis(
            user_id=current_user.id,
            analysis_type="health_record_analysis",
            input_data={"record_id": record_id, "data_type": record.data_type},
            result=analysis_result,
            confidence_score=analysis_result.get("confidence_score"),
            model_used="claude-3-5-sonnet",
            recommendations={"recommendations": analysis_result.get("recommendations", [])}
        )
        db.add(db_analysis)

        # Mark record as analyzed
        record.ai_analyzed = 1
        db.commit()
        db.refresh(db_analysis)

        return db_analysis

    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Failed to analyze health record: {str(e)}"
        )


@router.get("/my-analyses", response_model=list[AIAnalysisResponse])
async def get_my_analyses(
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db),
    skip: int = 0,
    limit: int = 50
):
    """Get all AI analyses for the current user."""
    analyses = db.query(AIAnalysis).filter(
        AIAnalysis.user_id == current_user.id
    ).order_by(AIAnalysis.created_at.desc()).offset(skip).limit(limit).all()
    return analyses


@router.get("/disease-dashboard/{disease_type}")
async def get_disease_dashboard(
    disease_type: str,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """Get aggregated data and insights for a specific disease type."""
    # Get questionnaires for this disease type
    questionnaires = db.query(UserQuestionnaire).join(
        UserQuestionnaire.template
    ).filter(
        UserQuestionnaire.user_id == current_user.id,
        UserQuestionnaire.status == "completed"
    ).all()

    # Get health records
    records = db.query(HealthRecord).filter(
        HealthRecord.user_id == current_user.id
    ).all()

    # Get analyses
    analyses = db.query(AIAnalysis).filter(
        AIAnalysis.user_id == current_user.id
    ).order_by(AIAnalysis.created_at.desc()).limit(10).all()

    return {
        "disease_type": disease_type,
        "questionnaires_count": len(questionnaires),
        "health_records_count": len(records),
        "recent_analyses": analyses,
        "risk_trend": "Low",  # This would be calculated from historical data
        "recommendations": [
            "Continue monitoring your symptoms",
            "Schedule regular check-ups",
            "Maintain healthy lifestyle habits"
        ]
    }
