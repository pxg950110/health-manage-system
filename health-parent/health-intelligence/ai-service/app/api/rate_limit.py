"""
速率限制和优化API路由
"""
from fastapi import APIRouter, HTTPException, Request, Response
from fastapi.responses import JSONResponse
import logging

from app.services.rate_limiter import rate_optimizer

logger = logging.getLogger(__name__)

router = APIRouter(prefix="/api/internal", tags=["内部管理"])
user_router = APIRouter(prefix="/api/rate-limit", tags=["速率限制"])


@user_router.get("/status")
async def get_rate_limit_status(user_id: int):
    """
    获取用户速率限制状态

    返回当前用户的速率限制信息
    """
    try:
        stats = rate_optimizer.rate_limiter.get_user_stats(user_id)
        return stats

    except Exception as e:
        logger.error(f"获取速率限制状态失败: {e}")
        raise HTTPException(status_code=500, detail=f"获取速率限制状态失败: {str(e)}")


@router.get("/stats")
async def get_optimization_stats():
    """
    获取优化统计信息

    返回缓存、队列和使用统计
    """
    try:
        stats = rate_optimizer.get_stats()
        return stats

    except Exception as e:
        logger.error(f"获取优化统计失败: {e}")
        raise HTTPException(status_code=500, detail=f"获取优化统计失败: {str(e)}")


@router.post("/cache/clear")
async def clear_cache(request_type: str = None):
    """
    清除缓存

    清除指定类型的缓存，或全部缓存
    """
    try:
        rate_optimizer.cache.invalidate(request_type)

        return {
            "message": "缓存已清除",
            "type": request_type or "全部"
        }

    except Exception as e:
        logger.error(f"清除缓存失败: {e}")
        raise HTTPException(status_code=500, detail=f"清除缓存失败: {str(e)}")


@router.get("/cache/stats")
async def get_cache_stats():
    """
    获取缓存统计

    返回缓存命中率等统计信息
    """
    try:
        stats = rate_optimizer.cache.get_stats()
        return stats

    except Exception as e:
        logger.error(f"获取缓存统计失败: {e}")
        raise HTTPException(status_code=500, detail=f"获取缓存统计失败: {str(e)}")


@router.get("/queue/stats")
async def get_queue_stats():
    """
    获取队列统计

    返回请求队列状态
    """
    try:
        stats = rate_optimizer.queue.get_stats()
        return stats

    except Exception as e:
        logger.error(f"获取队列统计失败: {e}")
        raise HTTPException(status_code=500, detail=f"获取队列统计失败: {str(e)}")


@router.get("/usage/daily")
async def get_daily_usage(date: str = None):
    """
    获取每日使用统计

    返回指定日期的使用统计
    """
    try:
        stats = rate_optimizer.tracker.get_daily_stats(date)
        return stats

    except Exception as e:
        logger.error(f"获取每日使用统计失败: {e}")
        raise HTTPException(status_code=500, detail=f"获取每日使用统计失败: {str(e)}")


@router.get("/usage/hourly")
async def get_hourly_usage(hours: int = 24):
    """
    获取每小时使用统计

    返回最近N小时的使用统计
    """
    try:
        stats = rate_optimizer.tracker.get_hourly_stats(hours)
        return stats

    except Exception as e:
        logger.error(f"获取每小时使用统计失败: {e}")
        raise HTTPException(status_code=500, detail=f"获取每小时使用统计失败: {str(e)}")


@router.get("/usage/by-type")
async def get_usage_by_type():
    """
    获取按类型的使用统计

    返回各请求类型的使用次数
    """
    try:
        stats = rate_optimizer.tracker.get_type_stats()
        return {"typeUsage": stats}

    except Exception as e:
        logger.error(f"获取类型使用统计失败: {e}")
        raise HTTPException(status_code=500, detail=f"获取类型使用统计失败: {str(e)}")


@router.get("/usage/cost")
async def get_cost_estimate():
    """
    获取成本估算

    返回API调用的预估成本
    """
    try:
        stats = rate_optimizer.tracker.get_cost_estimate()
        return stats

    except Exception as e:
        logger.error(f"获取成本估算失败: {e}")
        raise HTTPException(status_code=500, detail=f"获取成本估算失败: {str(e)}")


@router.post("/maintenance/cleanup")
async def run_cleanup():
    """
    运行清理任务

    清理过期缓存和旧记录
    """
    try:
        rate_optimizer.cleanup()

        return {
            "message": "清理完成",
            "timestamp": rate_optimizer.tracker.daily_usage.keys()
        }

    except Exception as e:
        logger.error(f"运行清理失败: {e}")
        raise HTTPException(status_code=500, detail=f"运行清理失败: {str(e)}")
