"""
随访模板API路由
"""

from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import List, Optional
from app.services.follow_up_template_service import (
    FollowUpTemplateService,
    FollowUpTemplateInput,
    FollowUpTemplateOutput
)

router = APIRouter(prefix="/api/ai/follow-up", tags=["随访模板"])

# 服务实例
template_service = FollowUpTemplateService()


@router.post("/template/generate", response_model=FollowUpTemplateOutput)
async def generate_template(input_data: FollowUpTemplateInput):
    """
    使用GLM5生成随访模板
    
    - **disease_name**: 疾病名称
    - **disease_category**: 疾病分类
    - **patient_group**: 患者群体
    - **follow_up_purpose**: 随访目的列表
    - **follow_up_frequency**: 随访频率
    - **follow_up_method**: 随访方式
    - **special_requirements**: 特殊要求(可选)
    """
    try:
        template = await template_service.generate_template(input_data)
        return template
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"生成模板失败: {str(e)}")


@router.post("/template/preview")
async def preview_template(input_data: FollowUpTemplateInput):
    """
    预览随访模板（不保存）
    """
    try:
        template = await template_service.generate_template(input_data)
        return {
            "code": 200,
            "message": "success",
            "data": template.dict()
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"预览模板失败: {str(e)}")


# 预定义的疾病分类
DISEASE_CATEGORIES = [
    {"value": "cardiovascular", "label": "心血管疾病"},
    {"value": "endocrine", "label": "内分泌代谢疾病"},
    {"value": "respiratory", "label": "呼吸系统疾病"},
    {"value": "digestive", "label": "消化系统疾病"},
    {"value": "nervous", "label": "神经系统疾病"},
    {"value": "musculoskeletal", "label": "骨骼肌肉疾病"},
    {"value": "oncology", "label": "肿瘤疾病"},
    {"value": "mental", "label": "精神心理疾病"},
    {"value": "chronic_kidney", "label": "慢性肾病"},
    {"value": "other", "label": "其他慢性病"}
]

# 随访目的选项
FOLLOW_UP_PURPOSES = [
    {"value": "disease_monitoring", "label": "病情监测"},
    {"value": "medication_guidance", "label": "用药指导"},
    {"value": "lifestyle", "label": "生活方式干预"},
    {"value": "complication_screening", "label": "并发症筛查"},
    {"value": "psychological_support", "label": "心理支持"},
    {"value": "rehabilitation", "label": "康复指导"},
    {"value": "health_education", "label": "健康教育"},
    {"value": "medication_compliance", "label": "用药依从性"}
]

# 随访频率选项
FOLLOW_UP_FREQUENCIES = [
    {"value": "weekly", "label": "每周"},
    {"value": "biweekly", "label": "每两周"},
    {"value": "monthly", "label": "每月"},
    {"value": "quarterly", "label": "每季度"},
    {"value": "semiannual", "label": "每半年"}
]

# 随访方式选项
FOLLOW_UP_METHODS = [
    {"value": "phone", "label": "电话随访"},
    {"value": "wechat", "label": "微信随访"},
    {"value": "sms", "label": "短信随访"},
    {"value": "outpatient", "label": "门诊随访"},
    {"value": "home_visit", "label": "上门随访"}
]


@router.get("/options/categories")
async def get_disease_categories():
    """获取疾病分类选项"""
    return {"code": 200, "data": DISEASE_CATEGORIES}


@router.get("/options/purposes")
async def get_follow_up_purposes():
    """获取随访目的选项"""
    return {"code": 200, "data": FOLLOW_UP_PURPOSES}


@router.get("/options/frequencies")
async def get_follow_up_frequencies():
    """获取随访频率选项"""
    return {"code": 200, "data": FOLLOW_UP_FREQUENCIES}


@router.get("/options/methods")
async def get_follow_up_methods():
    """获取随访方式选项"""
    return {"code": 200, "data": FOLLOW_UP_METHODS}
