"""
对话咨询服务
"""
import asyncio
import uuid
import json
from typing import Dict, Any, List, Optional
from datetime import datetime, timedelta
from collections import defaultdict
import logging

from app.config import settings
from app.services.glm_service import glm_service
from app.schemas.conversation import (
    ChatMessage, ConversationSession, ChatResponse,
    ConversationSummary
)

logger = logging.getLogger(__name__)


class ConversationService:
    """对话咨询服务类"""

    def __init__(self):
        """初始化服务"""
        # 内存存储（生产环境应使用Redis或数据库）
        self._sessions: Dict[str, ConversationSession] = {}
        self._user_sessions: Dict[int, List[str]] = defaultdict(list)
        self._feedback: List[Dict[str, Any]] = []

        # 配置
        self.MAX_MESSAGES_PER_SESSION = getattr(settings, 'MAX_MESSAGES_PER_SESSION', 50)
        self.SESSION_TIMEOUT_HOURS = getattr(settings, 'SESSION_TIMEOUT_HOURS', 24)
        self.MAX_CONTEXT_LENGTH = getattr(settings, 'MAX_CONTEXT_LENGTH', 8000)

    async def chat(self, user_id: int, message: str,
                   session_id: Optional[str] = None,
                   context: Optional[Dict[str, Any]] = None) -> ChatResponse:
        """
        处理聊天消息

        Args:
            user_id: 用户ID
            message: 用户消息
            session_id: 会话ID，首次对话为空
            context: 额外上下文信息

        Returns:
            聊天响应
        """
        # 获取或创建会话
        if session_id:
            session = self._get_session(session_id)
            if not session or session.userId != user_id:
                logger.warning(f"Session {session_id} not found or invalid user")
                session_id = None

        if not session_id:
            session = await self._create_session(user_id, message)
        else:
            # 更新会话时间和消息
            session.updatedAt = datetime.now()

        # 添加用户消息
        user_msg = ChatMessage(role="user", content=message)
        session.messages.append(user_msg)

        # 构建对话上下文
        conversation_context = self._build_conversation_context(
            session, context
        )

        # 调用AI获取回复
        try:
            response_data = await self._get_ai_response(
                message, conversation_context, session
            )

            # 添加助手消息
            assistant_msg = ChatMessage(role="assistant", content=response_data["response"])
            session.messages.append(assistant_msg)

            # 更新会话上下文
            if context:
                session.context.update(context)

            # 生成建议的后续问题
            suggestions = response_data.get("suggestions")

            # 创建响应
            chat_response = ChatResponse(
                sessionId=session.sessionId,
                message=response_data["response"],
                suggestions=suggestions,
                requiresMedicalAttention=response_data.get("requiresMedicalAttention", False),
                confidenceScore=response_data.get("confidenceScore", 0.7),
                modelUsed=response_data.get("modelUsed", settings.DEFAULT_MODEL)
            )

            return chat_response

        except Exception as e:
            logger.error(f"Chat failed: {e}")
            # 返回错误回复
            error_response = ChatResponse(
                sessionId=session.sessionId,
                message="抱歉，我遇到了一些问题。请稍后再试，或者联系专业医生。",
                confidenceScore=0.0,
                modelUsed="error"
            )
            return error_response

    async def get_conversation_history(self, user_id: int,
                                       session_id: str) -> Optional[ConversationSession]:
        """
        获取对话历史

        Args:
            user_id: 用户ID
            session_id: 会话ID

        Returns:
            对话会话
        """
        session = self._get_session(session_id)
        if session and session.userId == user_id:
            return session
        return None

    async def list_user_sessions(self, user_id: int,
                                  limit: int = 10) -> List[ConversationSession]:
        """
        获取用户的对话列表

        Args:
            user_id: 用户ID
            limit: 返回数量限制

        Returns:
            对话会话列表
        """
        session_ids = self._user_sessions.get(user_id, [])
        sessions = []

        for sid in reversed(session_ids[-limit:]):
            session = self._get_session(sid)
            if session:
                sessions.append(session)

        return sessions

    async def end_conversation(self, user_id: int, session_id: str,
                               summary: Optional[str] = None) -> ConversationSummary:
        """
        结束对话并生成总结

        Args:
            user_id: 用户ID
            session_id: 会话ID
            summary: 手动提供的总结

        Returns:
            对话总结
        """
        session = self._get_session(session_id)
        if not session or session.userId != user_id:
            raise ValueError("Session not found or invalid")

        if summary:
            conversation_summary = summary
            key_topics = []
            recommendations = []
            action_items = []
        else:
            # 使用AI生成总结
            summary_data = await self._generate_conversation_summary(session)
            conversation_summary = summary_data.get("summary", "")
            key_topics = summary_data.get("keyTopics", [])
            recommendations = summary_data.get("recommendations", [])
            action_items = summary_data.get("actionItems", [])

        return ConversationSummary(
            sessionId=session_id,
            summary=conversation_summary,
            keyTopics=key_topics,
            recommendations=recommendations,
            actionItems=action_items,
            requiresFollowUp=any(
                "follow-up" in r.lower() or "follow up" in r.lower()
                for r in recommendations
            )
        )

    async def save_feedback(self, session_id: str, user_id: int,
                            rating: int, comment: Optional[str] = None,
                            helpful: Optional[bool] = None) -> str:
        """
        保存用户反馈

        Args:
            session_id: 会话ID
            user_id: 用户ID
            rating: 评分 1-5
            comment: 评论
            helpful: 是否有帮助

        Returns:
            反馈ID
        """
        feedback_id = str(uuid.uuid4())

        feedback = {
            "feedbackId": feedback_id,
            "sessionId": session_id,
            "userId": user_id,
            "rating": rating,
            "comment": comment,
            "helpful": helpful,
            "timestamp": datetime.now().isoformat()
        }

        self._feedback.append(feedback)
        logger.info(f"Feedback saved: {feedback_id}")

        return feedback_id

    def cleanup_expired_sessions(self):
        """清理过期会话"""
        now = datetime.now()
        cutoff = now - timedelta(hours=self.SESSION_TIMEOUT_HOURS)

        expired_sessions = [
            sid for sid, session in self._sessions.items()
            if session.updatedAt < cutoff
        ]

        for sid in expired_sessions:
            session = self._sessions.pop(sid, None)
            if session:
                self._user_sessions[session.userId].remove(sid)
                logger.info(f"Cleaned up expired session: {sid}")

    async def _create_session(self, user_id: int, first_message: str) -> ConversationSession:
        """创建新会话"""
        session_id = str(uuid.uuid4())

        # 生成会话标题（使用前50个字符）
        title = first_message[:50] + "..." if len(first_message) > 50 else first_message

        session = ConversationSession(
            sessionId=session_id,
            userId=user_id,
            title=title
        )

        self._sessions[session_id] = session
        self._user_sessions[user_id].append(session_id)

        logger.info(f"Created new session: {session_id} for user: {user_id}")

        return session

    def _get_session(self, session_id: str) -> Optional[ConversationSession]:
        """获取会话"""
        return self._sessions.get(session_id)

    def _build_conversation_context(self, session: ConversationSession,
                                     additional_context: Optional[Dict[str, Any]]) -> str:
        """构建对话上下文字符串"""
        context_parts = []

        # 添加系统提示
        system_prompt = """你是一位专业的健康咨询助手，具备以下特点：
1. 友好、专业、富有同理心
2. 提供准确的健康信息和建议
3. 不会给出确诊，始终建议用户咨询专业医生
4. 关注用户的安全，遇到紧急情况立即建议就医
5. 使用简洁易懂的语言回答

重要提示：
- 所有建议仅供参考，不能替代专业医疗诊断
- 如遇紧急情况，请立即就医或拨打急救电话
"""
        context_parts.append(("system", system_prompt))

        # 添加对话历史（最近的消息）
        recent_messages = session.messages[-10:]  # 最近10条消息
        for msg in recent_messages:
            context_parts.append((msg.role, msg.content))

        # 添加额外上下文
        if additional_context:
            context_info = json.dumps(additional_context, ensure_ascii=False)
            context_parts.append(("system", f"用户背景信息：{context_info}"))

        return context_parts

    async def _get_ai_response(self, message: str, context: List[tuple],
                               session: ConversationSession) -> Dict[str, Any]:
        """获取AI回复"""
        # 构建messages格式
        messages = [
            {"role": role, "content": content}
            for role, content in context
        ]

        # 添加当前用户消息（如果不在上下文中）
        if not any(m["role"] == "user" and m["content"] == message for m in messages):
            messages.append({"role": "user", "content": message})

        # 调用GLM服务
        if glm_service.client:
            try:
                response = await asyncio.to_thread(
                    self._call_chat_api,
                    messages
                )

                return self._parse_chat_response(response)

            except Exception as e:
                logger.error(f"GLM API调用失败: {e}")
                return self._get_fallback_response(message)
        else:
            logger.warning("使用模拟聊天回复")
            return self._get_mock_response(message)

    def _call_chat_api(self, messages: List[Dict[str, str]]) -> str:
        """调用GLM聊天API"""
        response = glm_service.client.model_api.invoke(
            model=settings.DEFAULT_MODEL,
            messages=messages,
            max_tokens=settings.MAX_TOKENS,
            temperature=settings.TEMPERATURE
        )
        return response['choices'][0]['message']['content']

    def _parse_chat_response(self, response: str) -> Dict[str, Any]:
        """解析聊天响应"""
        return {
            "response": response,
            "modelUsed": settings.DEFAULT_MODEL,
            "confidenceScore": 0.8,
            "requiresMedicalAttention": self._detect_medical_urgency(response),
            "suggestions": self._generate_suggestions(response)
        }

    def _detect_medical_urgency(self, response: str) -> bool:
        """检测是否需要紧急就医"""
        urgency_keywords = [
            "立即就医", "马上", "紧急", "急救", "拨打120",
            "严重", "危险", "症状加重", "呼吸困难"
        ]
        return any(keyword in response for keyword in urgency_keywords)

    def _generate_suggestions(self, response: str) -> Optional[List[str]]:
        """生成建议的后续问题"""
        # 简单实现：根据响应内容生成建议
        suggestions = []

        if "症状" in response:
            suggestions.append("您还有其他症状吗？")
        if "饮食" in response or "吃" in response:
            suggestions.append("我想了解具体的饮食建议")
        if "运动" in response or "锻炼" in response:
            suggestions.append("适合我的运动方式有哪些？")
        if "检查" in response or "体检" in response:
            suggestions.append("需要做哪些具体检查？")

        if len(suggestions) > 3:
            suggestions = suggestions[:3]

        return suggestions if suggestions else None

    def _get_fallback_response(self, message: str) -> Dict[str, Any]:
        """获取降级响应"""
        return {
            "response": f"感谢您的咨询。关于您提到的'{message[:30]}...'，我建议您：\n\n1. 休息观察症状变化\n2. 如症状加重或持续，请及时就医\n3. 保持良好的生活习惯\n\n如有紧急情况，请立即就医或拨打急救电话。",
            "modelUsed": "fallback",
            "confidenceScore": 0.5,
            "requiresMedicalAttention": False,
            "suggestions": ["我需要了解更多信息", "症状什么时候需要担心？"]
        }

    def _get_mock_response(self, message: str) -> Dict[str, Any]:
        """获取模拟响应"""
        response = f"""感谢您的咨询！我是您的健康咨询助手。

关于您的问题：{message}

以下是一些建议：
1. 如果症状轻微，可以先观察休息
2. 保持健康的生活方式
3. 如症状持续或加重，建议及时就医

请记住，以上建议仅供参考，不能替代专业医疗诊断。如有紧急情况，请立即就医。

有什么其他我可以帮助您的吗？"""

        return {
            "response": response,
            "modelUsed": "mock",
            "confidenceScore": 0.7,
            "requiresMedicalAttention": False,
            "suggestions": ["我还有其他症状", "需要注意什么饮食禁忌？", "什么时候应该去看医生？"]
        }

    async def _generate_conversation_summary(self, session: ConversationSession) -> Dict[str, Any]:
        """生成对话总结"""
        # 简单实现：基于对话历史生成总结
        messages = session.messages

        # 提取关键信息
        user_messages = [m.content for m in messages if m.role == "user"]
        assistant_messages = [m.content for m in messages if m.role == "assistant"]

        summary = f"本次对话包含{len(user_messages)}轮交流。"

        # 关键话题（简单实现）
        key_topics = []
        for msg in user_messages:
            if "症状" in msg:
                key_topics.append("症状咨询")
            if "饮食" in msg or "吃" in msg:
                key_topics.append("饮食咨询")
            if "运动" in msg:
                key_topics.append("运动咨询")

        key_topics = list(set(key_topics))[:5]

        return {
            "summary": summary,
            "keyTopics": key_topics,
            "recommendations": [
                "保持健康生活方式",
                "定期体检",
                "如有不适及时就医"
            ],
            "actionItems": [
                "观察症状变化",
                "遵循健康建议"
            ]
        }

    def get_feedback_stats(self) -> Dict[str, Any]:
        """获取反馈统计"""
        if not self._feedback:
            return {
                "total": 0,
                "averageRating": 0,
                "ratingDistribution": {}
            }

        ratings = [f["rating"] for f in self._feedback]
        avg_rating = sum(ratings) / len(ratings)

        distribution = defaultdict(int)
        for r in ratings:
            distribution[r] += 1

        return {
            "total": len(self._feedback),
            "averageRating": round(avg_rating, 2),
            "ratingDistribution": dict(distribution)
        }


# 全局实例
conversation_service = ConversationService()
