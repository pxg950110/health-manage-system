"""
分析相关的Schema定义
"""
from pydantic import BaseModel, Field
from typing import Optional, List, Dict, Any
from datetime import datetime


class RiskAssessmentRequest(BaseModel):
    """风险评估请求"""

    userId: int = Field(..., description="用户ID")
    healthRecordId: Optional[int] = Field(None, description="健康记录ID")
    data: Dict[str, Any] = Field(..., description="评估数据")


class DiagnosisRequest(BaseModel):
    """诊断建议请求"""

    userId: int = Field(..., description="用户ID")
    symptoms: List[str] = Field(..., description="症状列表")
    healthData: Optional[Dict[str, Any]] = Field(None, description="健康数据")


class QuestionnaireAnalysisRequest(BaseModel):
    """问卷分析请求"""

    userId: int = Field(..., description="用户ID")
    questionnaireId: Optional[int] = Field(None, description="问卷ID")
    templateTitle: str = Field(..., description="问卷模板标题")
    diseaseType: str = Field(..., description="疾病类型")
    answers: Dict[str, Any] = Field(..., description="问卷答案")
    questions: List[Dict[str, Any]] = Field(..., description="问卷问题")


class AIAnalysisResponse(BaseModel):
    """AI分析响应"""

    result: Dict[str, Any] = Field(..., description="分析结果")
    confidenceScore: Optional[float] = Field(None, description="置信度分数 (0-1)")
    modelUsed: str = Field(..., description="使用的模型")
    recommendations: Optional[List[str]] = Field(None, description="推荐建议")
    timestamp: datetime = Field(default_factory=datetime.now, description="分析时间")


class HealthAdviceRequest(BaseModel):
    """健康建议请求"""

    userId: int = Field(..., description="用户ID")
    condition: str = Field(..., description="健康状况或疾病")
    context: Optional[Dict[str, Any]] = Field(None, description="上下文信息")


class HealthStatus(BaseModel):
    """健康检查响应"""

    status: str = Field(..., description="服务状态")
    version: str = Field(..., description="服务版本")
    timestamp: datetime = Field(default_factory=datetime.now)
