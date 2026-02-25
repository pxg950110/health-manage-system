from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from typing import List

from ..core.database import get_db
from ..models.user import User
from ..models.questionnaire import QuestionnaireTemplate, UserQuestionnaire
from ..schemas.questionnaire import (
    QuestionnaireTemplateCreate,
    QuestionnaireTemplateResponse,
    UserQuestionnaireCreate,
    UserQuestionnaireResponse,
)
from .auth import get_current_active_user

router = APIRouter()


# Questionnaire Template endpoints
@router.post("/templates", response_model=QuestionnaireTemplateResponse)
async def create_template(
    template: QuestionnaireTemplateCreate,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """Create a new questionnaire template."""
    db_template = QuestionnaireTemplate(
        title=template.title,
        description=template.description,
        disease_type=template.disease_type,
        questions=template.questions,
        created_by=current_user.id
    )
    db.add(db_template)
    db.commit()
    db.refresh(db_template)
    return db_template


@router.get("/templates", response_model=List[QuestionnaireTemplateResponse])
async def list_templates(
    skip: int = 0,
    limit: int = 100,
    disease_type: str = None,
    db: Session = Depends(get_db)
):
    """List all questionnaire templates."""
    query = db.query(QuestionnaireTemplate).filter(QuestionnaireTemplate.is_active == 1)
    if disease_type:
        query = query.filter(QuestionnaireTemplate.disease_type == disease_type)
    templates = query.offset(skip).limit(limit).all()
    return templates


@router.get("/templates/{template_id}", response_model=QuestionnaireTemplateResponse)
async def get_template(template_id: int, db: Session = Depends(get_db)):
    """Get a specific questionnaire template."""
    template = db.query(QuestionnaireTemplate).filter(
        QuestionnaireTemplate.id == template_id,
        QuestionnaireTemplate.is_active == 1
    ).first()
    if not template:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Questionnaire template not found"
        )
    return template


@router.put("/templates/{template_id}", response_model=QuestionnaireTemplateResponse)
async def update_template(
    template_id: int,
    template: QuestionnaireTemplateCreate,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """Update a questionnaire template."""
    db_template = db.query(QuestionnaireTemplate).filter(
        QuestionnaireTemplate.id == template_id
    ).first()
    if not db_template:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Questionnaire template not found"
        )

    db_template.title = template.title
    db_template.description = template.description
    db_template.disease_type = template.disease_type
    db_template.questions = template.questions

    db.commit()
    db.refresh(db_template)
    return db_template


@router.delete("/templates/{template_id}")
async def delete_template(
    template_id: int,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """Delete a questionnaire template (soft delete)."""
    db_template = db.query(QuestionnaireTemplate).filter(
        QuestionnaireTemplate.id == template_id
    ).first()
    if not db_template:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Questionnaire template not found"
        )

    db_template.is_active = 0
    db.commit()
    return {"message": "Questionnaire template deleted successfully"}


# User Questionnaire endpoints
@router.post("/submit", response_model=UserQuestionnaireResponse)
async def submit_questionnaire(
    questionnaire: UserQuestionnaireCreate,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """Submit a completed questionnaire."""
    # Check if template exists
    template = db.query(QuestionnaireTemplate).filter(
        QuestionnaireTemplate.id == questionnaire.template_id,
        QuestionnaireTemplate.is_active == 1
    ).first()
    if not template:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Questionnaire template not found"
        )

    db_questionnaire = UserQuestionnaire(
        user_id=current_user.id,
        template_id=questionnaire.template_id,
        answers=questionnaire.answers,
        status="completed"
    )
    db.add(db_questionnaire)
    db.commit()
    db.refresh(db_questionnaire)
    return db_questionnaire


@router.get("/my-questionnaires", response_model=List[UserQuestionnaireResponse])
async def get_my_questionnaires(
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """Get all questionnaires for the current user."""
    questionnaires = db.query(UserQuestionnaire).filter(
        UserQuestionnaire.user_id == current_user.id
    ).all()
    return questionnaires


@router.get("/{questionnaire_id}", response_model=UserQuestionnaireResponse)
async def get_questionnaire(
    questionnaire_id: int,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """Get a specific questionnaire."""
    questionnaire = db.query(UserQuestionnaire).filter(
        UserQuestionnaire.id == questionnaire_id,
        UserQuestionnaire.user_id == current_user.id
    ).first()
    if not questionnaire:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Questionnaire not found"
        )
    return questionnaire
