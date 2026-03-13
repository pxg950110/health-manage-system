"""
对话咨询API路由
"""
from fastapi import APIRouter, HTTPException, Query
import logging

from app.schemas.conversation import (
    ChatRequest,
    ChatResponse,
    ConversationSession,
    ConversationListResponse,
    FeedbackRequest,
    FeedbackResponse,
    EndConversationRequest,
    ConversationSummary
)
from app.services.conversation_service import conversation_service

logger = logging.getLogger(__name__)

router = APIRouter(prefix="/api/chat", tags=["对话咨询"])


@router.post("/message", response_model=ChatResponse)
async def chat_message(request: ChatRequest):
    """
    发送聊天消息

    支持多轮对话式健康咨询
    """
    try:
        logger.info(f"收到聊天请求: userId={request.userId}, sessionId={request.sessionId}")

        response = await conversation_service.chat(
            user_id=request.userId,
            message=request.message,
            session_id=request.sessionId,
            context=request.context
        )

        return response

    except Exception as e:
        logger.error(f"聊天处理失败: {e}")
        raise HTTPException(status_code=500, detail=f"聊天处理失败: {str(e)}")


@router.get("/history/{session_id}", response_model=ConversationSession)
async def get_conversation_history(
    user_id: int = Query(..., description="用户ID"),
    session_id: str = ...,
):
    """
    获取对话历史

    获取指定会话的完整对话历史
    """
    try:
        session = await conversation_service.get_conversation_history(user_id, session_id)

        if not session:
            raise HTTPException(status_code=404, detail="会话不存在")

        return session

    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"获取对话历史失败: {e}")
        raise HTTPException(status_code=500, detail=f"获取对话历史失败: {str(e)}")


@router.get("/sessions", response_model=ConversationListResponse)
async def list_conversations(
    user_id: int = Query(..., description="用户ID"),
    limit: int = Query(10, ge=1, le=50, description="返回数量限制")
):
    """
    获取用户的对话列表

    返回用户最近的对话会话列表
    """
    try:
        sessions = await conversation_service.list_user_sessions(user_id, limit)

        return ConversationListResponse(
            sessions=sessions,
            total=len(sessions)
        )

    except Exception as e:
        logger.error(f"获取对话列表失败: {e}")
        raise HTTPException(status_code=500, detail=f"获取对话列表失败: {str(e)}")


@router.post("/end", response_model=ConversationSummary)
async def end_conversation(request: EndConversationRequest):
    """
    结束对话

    结束当前对话并生成总结
    """
    try:
        logger.info(f"结束对话: userId={request.userId}, sessionId={request.sessionId}")

        summary = await conversation_service.end_conversation(
            user_id=request.userId,
            session_id=request.sessionId,
            summary=request.summary
        )

        return summary

    except ValueError as e:
        raise HTTPException(status_code=404, detail=str(e))
    except Exception as e:
        logger.error(f"结束对话失败: {e}")
        raise HTTPException(status_code=500, detail=f"结束对话失败: {str(e)}")


@router.post("/feedback", response_model=FeedbackResponse)
async def submit_feedback(request: FeedbackRequest):
    """
    提交反馈

    对AI回复进行评分和反馈，用于持续优化
    """
    try:
        logger.info(f"收到反馈: userId={request.userId}, sessionId={request.sessionId}, rating={request.rating}")

        feedback_id = await conversation_service.save_feedback(
            session_id=request.sessionId,
            user_id=request.userId,
            rating=request.rating,
            comment=request.comment,
            helpful=request.helpful
        )

        return FeedbackResponse(
            feedbackId=feedback_id,
            message="感谢您的反馈！"
        )

    except Exception as e:
        logger.error(f"保存反馈失败: {e}")
        raise HTTPException(status_code=500, detail=f"保存反馈失败: {str(e)}")


@router.get("/feedback/stats")
async def get_feedback_stats():
    """
    获取反馈统计

    获取所有用户的反馈统计数据
    """
    try:
        stats = conversation_service.get_feedback_stats()
        return stats

    except Exception as e:
        logger.error(f"获取反馈统计失败: {e}")
        raise HTTPException(status_code=500, detail=f"获取反馈统计失败: {str(e)}")


@router.post("/cleanup")
async def cleanup_expired_sessions():
    """
    清理过期会话

    清理超时的对话会话（通常由定时任务调用）
    """
    try:
        conversation_service.cleanup_expired_sessions()
        return {"message": "清理完成"}

    except Exception as e:
        logger.error(f"清理会话失败: {e}")
        raise HTTPException(status_code=500, detail=f"清理会话失败: {str(e)}")
