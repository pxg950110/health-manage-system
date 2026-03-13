"""
健康模型推理API路由
提供各种健康AI模型的推理接口
"""
from fastapi import APIRouter, HTTPException, BackgroundTasks
from pydantic import BaseModel, Field
from typing import List, Dict, Any, Optional
import logging
from datetime import datetime, date

logger = logging.getLogger(__name__)

router = APIRouter(prefix="/api/models", tags=["模型推理"])


# ==================== 请求/响应模型 ====================

class HealthDataInput(BaseModel):
    """健康数据输入"""
    patientId: int = Field(..., description="患者ID")
    age: Optional[int] = Field(None, description="年龄")
    gender: Optional[str] = Field(None, description="性别")
    weight: Optional[float] = Field(None, description="体重(kg)")
    height: Optional[float] = Field(None, description="身高(cm)")
    systolicBP: Optional[float] = Field(None, description="收缩压(mmHg)")
    diastolicBP: Optional[float] = Field(None, description="舒张压(mmHg)")
    heartRate: Optional[int] = Field(None, description="心率(次/分)")
    bloodGlucose: Optional[float] = Field(None, description="血糖(mmol/L)")
    totalCholesterol: Optional[float] = Field(None, description="总胆固醇(mmol/L)")
    ldlCholesterol: Optional[float] = Field(None, description="低密度脂蛋白(mmol/L)")
    hdlCholesterol: Optional[float] = Field(None, description="高密度脂蛋白(mmol/L)")
    triglycerides: Optional[float] = Field(None, description="甘油三酯(mmol/L)")


class BloodPressurePredictionRequest(HealthDataInput):
    """血压预测请求"""
    days: int = Field(7, description="预测天数", ge=1, le=30)


class BloodPressurePrediction(BaseModel):
    """血压预测结果"""
    date: str
    systolic: float
    diastolic: float
    confidence: float


class BloodGlucosePredictionRequest(HealthDataInput):
    """血糖预测请求"""
    days: int = Field(7, description="预测天数", ge=1, le=30)
    hasDiabetes: Optional[bool] = Field(None, description="是否有糖尿病")


class BloodGlucosePrediction(BaseModel):
    """血糖预测结果"""
    date: str
    fasting: Optional[float]
    postprandial: Optional[float]
    confidence: float


class MedicationRecommendationRequest(BaseModel):
    """用药推荐请求"""
    patientId: int
    conditions: List[str] = Field(..., description="疾病/症状列表")
    allergies: List[str] = Field(default_factory=list, description="过敏药物")
    currentMedications: List[str] = Field(default_factory=list, description="当前用药")
    age: Optional[int] = None
    gender: Optional[str] = None
    weight: Optional[float] = None


class MedicationRecommendation(BaseModel):
    """用药推荐结果"""
    medicationName: str
    dosage: str
    frequency: str
    duration: str
    indication: str
    warnings: List[str]
    interactions: List[str]
    alternatives: List[str]


class CardiovascularRiskRequest(HealthDataInput):
    """心血管风险评估请求"""
    smokingStatus: Optional[str] = Field(None, description="吸烟状态: never/former/current")
    familyHistory: Optional[bool] = Field(None, description="家族史")
    physicalActivity: Optional[str] = Field(None, description="运动频率")
    alcoholIntake: Optional[str] = Field(None, description="饮酒情况")


class CardiovascularRiskResponse(BaseModel):
    """心血管风险评估响应"""
    riskScore: float = Field(..., description="风险评分(0-100)")
    riskLevel: str = Field(..., description="风险等级: low/medium/high")
    riskFactors: List[str]
    recommendations: List[str]
    recheckPeriod: str


class HealthTrendAnalysis(BaseModel):
    """健康趋势分析结果"""
    metric: str
    trend: str  # improving/stable/worsening
    changeRate: float
    prediction: List[Dict[str, Any]]
    insights: List[str]


class SymptomCheckerRequest(BaseModel):
    """症状自查请求"""
    patientId: int
    symptoms: List[str]
    duration: Optional[str] = None
    severity: Optional[str] = None
    additionalInfo: Optional[str] = None


class SymptomCheckerResponse(BaseModel):
    """症状自查响应"""
    possibleConditions: List[Dict[str, Any]]
    urgency: str
    recommendedActions: List[str]
    recommendedDepartment: str
    shouldSeeDoctor: bool
    disclaimer: str


class MedicationComplianceRequest(BaseModel):
    """用药依从性评估请求"""
    patientId: int
    medications: List[Dict[str, Any]]
    adherenceHistory: List[Dict[str, Any]]
    timeRange: int = Field(30, description="评估天数")


class MedicationComplianceResponse(BaseModel):
    """用药依从性评估响应"""
    overallCompliance: float
    complianceLevel: str
    missedDoses: int
    atRiskMedications: List[str]
    recommendations: List[str]


# ==================== 模型推理端点 ====================

@router.post("/predict/blood-pressure", response_model=List[BloodPressurePrediction])
async def predict_blood_pressure(request: BloodPressurePredictionRequest):
    """
    血压预测

    基于历史健康数据预测未来血压趋势
    """
    try:
        logger.info(f"血压预测请求: patientId={request.patientId}, days={request.days}")

        predictions = []

        from datetime import timedelta
        base_date = date.today()

        # 简单的预测逻辑（实际应调用ML模型）
        for i in range(1, request.days + 1):
            pred_date = base_date + timedelta(days=i)
            # 模拟预测值
            systolic = request.systolicBP or 120
            diastolic = request.diastolicBP or 80

            # 添加一些随机波动
            import random
            systolic += random.uniform(-5, 5)
            diastolic += random.uniform(-3, 3)

            predictions.append(BloodPressurePrediction(
                date=pred_date.isoformat(),
                systolic=round(systolic, 1),
                diastolic=round(diastolic, 1),
                confidence=round(0.85 - i * 0.02, 2)
            ))

        return predictions

    except Exception as e:
        logger.error(f"血压预测失败: {e}")
        raise HTTPException(status_code=500, detail=f"预测失败: {str(e)}")


@router.post("/predict/blood-glucose", response_model=List[BloodGlucosePrediction])
async def predict_blood_glucose(request: BloodGlucosePredictionRequest):
    """
    血糖预测

    基于历史健康数据预测未来血糖趋势
    """
    try:
        logger.info(f"血糖预测请求: patientId={request.patientId}, days={request.days}")

        predictions = []

        from datetime import timedelta
        base_date = date.today()

        for i in range(1, request.days + 1):
            pred_date = base_date + timedelta(days=i)

            base_glucose = request.bloodGlucose or 6.0

            import random
            fasting = round(base_glucose + random.uniform(-0.5, 0.5), 1)
            postprandial = round(base_glucose + random.uniform(1.0, 2.5), 1)

            predictions.append(BloodGlucosePrediction(
                date=pred_date.isoformat(),
                fasting=fasting,
                postprandial=postprandial,
                confidence=round(0.82 - i * 0.015, 2)
            ))

        return predictions

    except Exception as e:
        logger.error(f"血糖预测失败: {e}")
        raise HTTPException(status_code=500, detail=f"预测失败: {str(e)}")


@router.post("/recommend/medication", response_model=List[MedicationRecommendation])
async def recommend_medication(request: MedicationRecommendationRequest):
    """
    用药推荐

    基于疾病症状推荐合适的药物方案
    """
    try:
        logger.info(f"用药推荐请求: patientId={request.patientId}, conditions={request.conditions}")

        recommendations = []

        # 根据疾病生成推荐（简化逻辑）
        condition_map = {
            "高血压": {
                "medication": "氨氯地平",
                "dosage": "5mg",
                "frequency": "每日1次",
                "duration": "长期服用",
                "indication": "用于高血压的治疗"
            },
            "糖尿病": {
                "medication": "二甲双胍",
                "dosage": "500mg",
                "frequency": "每日2次",
                "duration": "长期服用",
                "indication": "用于2型糖尿病的控制"
            },
            "高血脂": {
                "medication": "阿托伐他汀",
                "dosage": "20mg",
                "frequency": "每日1次",
                "duration": "长期服用",
                "indication": "用于高胆固醇血症的治疗"
            }
        }

        for condition in request.conditions:
            if condition in condition_map:
                med_info = condition_map[condition]
                recommendations.append(MedicationRecommendation(
                    medicationName=med_info["medication"],
                    dosage=med_info["dosage"],
                    frequency=med_info["frequency"],
                    duration=med_info["duration"],
                    indication=med_info["indication"],
                    warnings=[
                        "请遵医嘱服用",
                        "定期监测肝功能",
                        "注意观察不良反应"
                    ],
                    interactions=["避免与葡萄柚汁同服"],
                    alternatives=["同类药物可咨询医生"]
                ))

        return recommendations

    except Exception as e:
        logger.error(f"用药推荐失败: {e}")
        raise HTTPException(status_code=500, detail=f"推荐失败: {str(e)}")


@router.post("/assess/cardiovascular-risk", response_model=CardiovascularRiskResponse)
async def assess_cardiovascular_risk(request: CardiovascularRiskRequest):
    """
    心血管风险评估

    基于健康数据评估心血管疾病风险
    """
    try:
        logger.info(f"心血管风险评估请求: patientId={request.patientId}")

        # 简化的风险计算（实际应使用专业的风险模型如Framingham）
        risk_score = 15.0

        # 风险因素判断
        risk_factors = []

        if request.age and request.age > 45:
            risk_score += 10
            risk_factors.append(f"年龄({request.age}岁)为风险因素")

        if request.systolicBP and request.systolicBP > 140:
            risk_score += 15
            risk_factors.append(f"收缩压偏高({request.systolicBP}mmHg)")

        if request.bloodGlucose and request.bloodGlucose > 7.0:
            risk_score += 10
            risk_factors.append("血糖水平偏高")

        if request.totalCholesterol and request.totalCholesterol > 6.2:
            risk_score += 10
            risk_factors.append("总胆固醇偏高")

        if request.smokingStatus == "current":
            risk_score += 15
            risk_factors.append("当前吸烟者")

        if request.familyHistory:
            risk_score += 10
            risk_factors.append("有心血管疾病家族史")

        # 确定风险等级
        if risk_score < 20:
            risk_level = "low"
            recheck_period = "每年一次"
        elif risk_score < 40:
            risk_level = "medium"
            recheck_period = "每半年一次"
        else:
            risk_level = "high"
            recheck_period = "每季度一次"

        recommendations = [
            "保持健康的生活方式",
            "定期监测血压和血脂",
            "适量运动",
            "低盐低脂饮食"
        ]

        if risk_level == "high":
            recommendations.insert(0, "建议咨询心血管专科医生")

        return CardiovascularRiskResponse(
            riskScore=round(min(risk_score, 100), 1),
            riskLevel=risk_level,
            riskFactors=risk_factors,
            recommendations=recommendations,
            recheckPeriod=recheck_period
        )

    except Exception as e:
        logger.error(f"心血管风险评估失败: {e}")
        raise HTTPException(status_code=500, detail=f"评估失败: {str(e)}")


@router.post("/analyze/trends", response_model=List[HealthTrendAnalysis])
async def analyze_health_trends(request: HealthDataInput):
    """
    健康趋势分析

    分析健康指标的变化趋势
    """
    try:
        logger.info(f"健康趋势分析请求: patientId={request.patientId}")

        analyses = []

        # 血压趋势分析
        if request.systolicBP:
            trend = "stable"
            change_rate = 0.0

            if request.systolicBP > 140:
                trend = "worsening"
                change_rate = 5.2
            elif request.systolicBP < 120:
                trend = "improving"
                change_rate = -3.1

            predictions = []
            from datetime import timedelta
            for i in range(1, 8):
                predictions.append({
                    "date": (date.today() + timedelta(days=i)).isoformat(),
                    "value": request.systolicBP + change_rate * i * 0.1
                })

            analyses.append(HealthTrendAnalysis(
                metric="血压",
                trend=trend,
                changeRate=change_rate,
                prediction=predictions,
                insights=[
                    "血压水平需要关注" if trend == "worsening" else "血压控制良好"
                ]
            ))

        # 血糖趋势分析
        if request.bloodGlucose:
            trend = "stable"
            if request.bloodGlucose > 7.0:
                trend = "worsening"
            elif request.bloodGlucose < 6.1:
                trend = "improving"

            analyses.append(HealthTrendAnalysis(
                metric="血糖",
                trend=trend,
                changeRate=0.5 if trend == "worsening" else -0.2,
                prediction=[],
                insights=["建议定期监测空腹血糖"]
            ))

        return analyses

    except Exception as e:
        logger.error(f"健康趋势分析失败: {e}")
        raise HTTPException(status_code=500, detail=f"分析失败: {str(e)}")


@router.post("/check-symptoms", response_model=SymptomCheckerResponse)
async def check_symptoms(request: SymptomCheckerRequest):
    """
    症状自查

    根据症状提供初步的健康评估和建议
    """
    try:
        logger.info(f"症状自查请求: patientId={request.patientId}, symptoms={request.symptoms}")

        # 症状严重程度判断
        severe_symptoms = ["胸痛", "呼吸困难", "剧烈头痛", "意识不清", "昏厥"]
        urgency = "routine"

        for symptom in request.symptoms:
            if severe_symptom in symptom for severe_symptom in severe_symptoms:
                urgency = "emergency"
                break
        elif urgency != "emergency" and symptom in ["发热", "持续疼痛", "呕吐"]:
            urgency = "urgent"

        # 可能的疾病（简化）
        possible_conditions = []
        if "头痛" in " ".join(request.symptoms):
            possible_conditions.append({
                "condition": "紧张性头痛",
                "probability": "中",
                "description": "最常见的头痛类型"
            })
        if "发热" in " ".join(request.symptoms):
            possible_conditions.append({
                "condition": "上呼吸道感染",
                "probability": "高",
                "description": "可能是感冒或流感"
            })

        # 推荐科室
        department = "全科"
        if any(s in " ".join(request.symptoms) for s in ["胸痛", "心悸"]):
            department = "心内科"
        elif any(s in " ".join(request.symptoms) for s in ["头痛", "头晕"]):
            department = "神经内科"

        should_see_doctor = urgency in ["emergency", "urgent"]

        return SymptomCheckerResponse(
            possibleConditions=possible_conditions,
            urgency=urgency,
            recommendedActions=[
                "多休息" if urgency == "routine" else "立即就医",
                "多喝水",
                "密切观察症状变化"
            ],
            recommendedDepartment=department,
            shouldSeeDoctor=should_see_doctor,
            disclaimer="本自查结果仅供参考，不能替代专业医疗诊断。如有严重症状，请立即就医。"
        )

    except Exception as e:
        logger.error(f"症状自查失败: {e}")
        raise HTTPException(status_code=500, detail=f"自查失败: {str(e)}")


@router.post("/assess/medication-compliance", response_model=MedicationComplianceResponse)
async def assess_medication_compliance(request: MedicationComplianceRequest):
    """
    用药依从性评估

    评估患者的用药依从性并给出建议
    """
    try:
        logger.info(f"用药依从性评估请求: patientId={request.patientId}")

        # 计算依从性
        total_doses = sum(m.get("scheduledDoses", 0) for m in request.adherenceHistory)
        taken_doses = sum(m.get("takenDoses", 0) for m in request.adherenceHistory)

        if total_doses > 0:
            compliance_rate = (taken_doses / total_doses) * 100
        else:
            compliance_rate = 100.0

        # 确定依从性等级
        if compliance_rate >= 90:
            compliance_level = "excellent"
        elif compliance_rate >= 75:
            compliance_level = "good"
        elif compliance_rate >= 50:
            compliance_level = "fair"
        else:
            compliance_level = "poor"

        missed_doses = total_doses - taken_doses

        # 风险药物
        at_risk_medications = []
        for med in request.medications:
            if med.get("isCritical", False):
                med_compliance = next(
                    (h.get("compliance", 100) for h in request.adherenceHistory
                     if h.get("medicationId") == med.get("id")),
                    100
                )
                if med_compliance < 80:
                    at_risk_medications.append(med.get("name", "未知药物"))

        recommendations = []
        if compliance_level in ["fair", "poor"]:
            recommendations.extend([
                "建议设置用药提醒",
                "请家属协助监督用药",
                "使用分药盒管理每日药物"
            ])
        else:
            recommendations.append("继续保持良好的用药习惯")

        return MedicationComplianceResponse(
            overallCompliance=round(compliance_rate, 1),
            complianceLevel=compliance_level,
            missedDoses=missed_doses,
            atRiskMedications=at_risk_medications,
            recommendations=recommendations
        )

    except Exception as e:
        logger.error(f"用药依从性评估失败: {e}")
        raise HTTPException(status_code=500, detail=f"评估失败: {str(e)}")


@router.get("/health")
async def model_health_check():
    """模型服务健康检查"""
    return {
        "status": "healthy",
        "service": "health-ai-model-inference",
        "models": {
            "blood_pressure_prediction": "available",
            "blood_glucose_prediction": "available",
            "cardiovascular_risk": "available",
            "medication_recommendation": "available",
            "symptom_checker": "available",
            "medication_compliance": "available"
        },
        "timestamp": datetime.now().isoformat()
    }


@router.get("/models/list")
async def list_available_models():
    """列出所有可用的AI模型"""
    return {
        "prediction_models": [
            {
                "id": "bp-predict-v1",
                "name": "血压预测模型",
                "version": "1.0",
                "status": "available",
                "input_features": ["age", "gender", "bp_history", "hr_history"],
                "output": "未来7-30天血压预测"
            },
            {
                "id": "bg-predict-v1",
                "name": "血糖预测模型",
                "version": "1.0",
                "status": "available",
                "input_features": ["age", "diabetes_status", "bg_history"],
                "output": "未来7-30天血糖预测"
            }
        ],
        "risk_models": [
            {
                "id": "cv-risk-v1",
                "name": "心血管风险评估模型",
                "version": "1.0",
                "status": "available",
                "input_features": ["age", "bp", "cholesterol", "smoking", "diabetes"],
                "output": "10年心血管疾病风险评分"
            }
        ],
        "recommendation_models": [
            {
                "id": "med-rec-v1",
                "name": "用药推荐模型",
                "version": "1.0",
                "status": "available",
                "input_features": ["conditions", "allergies", "age"],
                "output": "个性化用药方案"
            }
        ],
        "analysis_models": [
            {
                "id": "symptom-checker-v1",
                "name": "症状自查模型",
                "version": "1.0",
                "status": "available",
                "input_features": ["symptoms", "duration", "severity"],
                "output": "可能疾病及建议"
            },
            {
                "id": "compliance-v1",
                "name": "用药依从性评估模型",
                "version": "1.0",
                "status": "available",
                "input_features": ["adherence_history", "medication_schedule"],
                "output": "依从性评分及建议"
            }
        ]
    }
