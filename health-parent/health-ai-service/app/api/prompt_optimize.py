"""
提示词优化API路由
"""
from fastapi import APIRouter, HTTPException, Query
import logging

from app.services.prompt_optimizer import prompt_optimizer

logger = logging.getLogger(__name__)

router = APIRouter(prefix="/api/prompts", tags=["提示词优化"])


@router.get("/templates")
async def list_templates(category: str = Query(None, description="模板分类")):
    """
    获取提示词模板列表

    返回所有可用的提示词模板
    """
    try:
        templates = prompt_optimizer.list_templates(category=category)

        result = [
            {
                "templateId": t.template_id,
                "name": t.name,
                "category": t.category,
                "version": t.version,
                "variables": t.variables,
                "usageCount": t.usage_count,
                "averageRating": t.average_rating
            }
            for t in templates
        ]

        return {"templates": result, "total": len(result)}

    except Exception as e:
        logger.error(f"获取模板列表失败: {e}")
        raise HTTPException(status_code=500, detail=f"获取模板列表失败: {str(e)}")


@router.get("/templates/{template_id}")
async def get_template(template_id: str):
    """
    获取提示词模板详情

    返回指定模板的完整信息
    """
    try:
        template = prompt_optimizer.get_template(template_id)

        if not template:
            raise HTTPException(status_code=404, detail="模板不存在")

        return {
            "templateId": template.template_id,
            "name": template.name,
            "category": template.category,
            "template": template.template,
            "variables": template.variables,
            "version": template.version,
            "usageCount": template.usage_count,
            "averageRating": template.average_rating,
            "createdAt": template.created_at.isoformat()
        }

    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"获取模板详情失败: {e}")
        raise HTTPException(status_code=500, detail=f"获取模板详情失败: {str(e)}")


@router.post("/templates/{template_id}/render")
async def render_template(template_id: str, variables: dict):
    """
    渲染提示词模板

    使用提供的变量渲染模板
    """
    try:
        rendered = prompt_optimizer.render_template(template_id, **variables)

        return {
            "templateId": template_id,
            "renderedPrompt": rendered
        }

    except ValueError as e:
        raise HTTPException(status_code=404, detail=str(e))
    except Exception as e:
        logger.error(f"渲染模板失败: {e}")
        raise HTTPException(status_code=500, detail=f"渲染模板失败: {str(e)}")


@router.post("/templates/{template_id}/feedback")
async def record_feedback(template_id: str,
                          rating: float = Query(..., ge=1.0, le=5.0, description="评分 1-5"),
                          feedback: str = Query(None, description="反馈意见"),
                          metadata: dict = None):
    """
    记录模板使用反馈

    记录用户对模板的评分和反馈，用于持续优化
    """
    try:
        template = prompt_optimizer.get_template(template_id)
        if not template:
            raise HTTPException(status_code=404, detail="模板不存在")

        prompt_optimizer.record_usage(
            template_id=template_id,
            rating=rating,
            feedback=feedback,
            metadata=metadata
        )

        return {
            "message": "反馈已记录",
            "templateId": template_id,
            "rating": rating
        }

    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"记录反馈失败: {e}")
        raise HTTPException(status_code=500, detail=f"记录反馈失败: {str(e)}")


@router.get("/feedback/analysis")
async def analyze_feedback():
    """
    分析反馈数据

    返回所有模板的反馈分析报告
    """
    try:
        analysis = prompt_optimizer.analyze_feedback()
        return analysis

    except Exception as e:
        logger.error(f"分析反馈失败: {e}")
        raise HTTPException(status_code=500, detail=f"分析反馈失败: {str(e)}")


@router.get("/optimization/suggestions")
async def get_optimization_suggestions():
    """
    获取优化建议

    基于反馈数据生成模板优化建议
    """
    try:
        suggestions = prompt_optimizer.generate_optimization_suggestions()

        return {
            "suggestions": suggestions,
            "total": len(suggestions)
        }

    except Exception as e:
        logger.error(f"生成优化建议失败: {e}")
        raise HTTPException(status_code=500, detail=f"生成优化建议失败: {str(e)}")


@router.post("/templates/{template_id}/optimize")
async def optimize_template(template_id: str,
                             improvement_target: str = Query(..., description="改进目标")):
    """
    优化提示词模板

    为指定模板生成优化方案
    """
    try:
        result = prompt_optimizer.optimize_prompt(
            template_id=template_id,
            improvement_target=improvement_target
        )

        return result

    except ValueError as e:
        raise HTTPException(status_code=404, detail=str(e))
    except Exception as e:
        logger.error(f"优化模板失败: {e}")
        raise HTTPException(status_code=500, detail=f"优化模板失败: {str(e)}")


@router.get("/optimization/log")
async def get_optimization_log(limit: int = Query(20, ge=1, le=100, description="返回数量限制")):
    """
    获取优化日志

    返回提示词优化历史记录
    """
    try:
        log = prompt_optimizer.get_optimization_log(limit=limit)
        return {"log": log, "total": len(log)}

    except Exception as e:
        logger.error(f"获取优化日志失败: {e}")
        raise HTTPException(status_code=500, detail=f"获取优化日志失败: {str(e)}")


@router.post("/templates/{template_id}/versions")
async def create_template_version(template_id: str,
                                   new_template: str,
                                   changes: list):
    """
    创建新版本模板

    基于现有模板创建新版本
    """
    try:
        new_template_obj = prompt_optimizer.create_template_version(
            base_template_id=template_id,
            new_template=new_template,
            changes=changes
        )

        return {
            "message": "新版本已创建",
            "templateId": new_template_obj.template_id,
            "version": new_template_obj.version
        }

    except ValueError as e:
        raise HTTPException(status_code=404, detail=str(e))
    except Exception as e:
        logger.error(f"创建模板版本失败: {e}")
        raise HTTPException(status_code=500, detail=f"创建模板版本失败: {str(e)}")
