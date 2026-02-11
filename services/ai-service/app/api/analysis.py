"""
分析API路由
"""
from fastapi import APIRouter, HTTPException
import logging

from app.schemas.analysis import (
    RiskAssessmentRequest,
    DiagnosisRequest,
    QuestionnaireAnalysisRequest,
    HealthAdviceRequest,
    AIAnalysisResponse,
    HealthStatus
)
from app.services.claude_service import claude_service

logger = logging.getLogger(__name__)

router = APIRouter(prefix="/api/ai", tags=["AI分析"])


@router.post("/analyze/risk", response_model=AIAnalysisResponse)
async def analyze_risk(request: RiskAssessmentRequest):
    """
    健康风险评估

    根据用户的健康数据进行风险评估分析
    """
    try:
        logger.info(f"收到风险评估请求: userId={request.userId}")

        result = await claude_service.analyze_risk(
            user_id=request.userId,
            data=request.data
        )

        return AIAnalysisResponse(**result)

    except Exception as e:
        logger.error(f"风险评估失败: {e}")
        raise HTTPException(status_code=500, detail=f"风险评估失败: {str(e)}")


@router.post("/analyze/diagnosis", response_model=AIAnalysisResponse)
async def analyze_diagnosis(request: DiagnosisRequest):
    """
    诊断建议

    根据症状和健康数据提供诊断建议
    """
    try:
        logger.info(f"收到诊断建议请求: userId={request.userId}, symptoms={request.symptoms}")

        result = await claude_service.suggest_diagnosis(
            user_id=request.userId,
            symptoms=request.symptoms,
            health_data=request.healthData
        )

        return AIAnalysisResponse(**result)

    except Exception as e:
        logger.error(f"诊断建议失败: {e}")
        raise HTTPException(status_code=500, detail=f"诊断建议失败: {str(e)}")


@router.post("/analyze/questionnaire", response_model=AIAnalysisResponse)
async def analyze_questionnaire(request: QuestionnaireAnalysisRequest):
    """
    问卷分析

    分析用户填写的问卷答案
    """
    try:
        logger.info(f"收到问卷分析请求: userId={request.userId}, template={request.templateTitle}")

        result = await claude_service.analyze_questionnaire(
            user_id=request.userId,
            template_title=request.templateTitle,
            disease_type=request.diseaseType,
            answers=request.answers,
            questions=request.questions
        )

        return AIAnalysisResponse(**result)

    except Exception as e:
        logger.error(f"问卷分析失败: {e}")
        raise HTTPException(status_code=500, detail=f"问卷分析失败: {str(e)}")


@router.post("/analyze/health-advice", response_model=AIAnalysisResponse)
async def generate_health_advice(request: HealthAdviceRequest):
    """
    健康建议

    根据健康状况或疾病生成健康建议
    """
    try:
        logger.info(f"收到健康建议请求: userId={request.userId}, condition={request.condition}")

        result = await claude_service.generate_health_advice(
            user_id=request.userId,
            condition=request.condition,
            context=request.context
        )

        return AIAnalysisResponse(**result)

    except Exception as e:
        logger.error(f"健康建议生成失败: {e}")
        raise HTTPException(status_code=500, detail=f"健康建议生成失败: {str(e)}")


@router.get("/health", response_model=HealthStatus)
async def health_check():
    """
    健康检查
    """
    from app.config import settings

    return HealthStatus(
        status="healthy",
        version=settings.APP_VERSION
    )
