"""
对话咨询相关的Schema定义
"""
from pydantic import BaseModel, Field
from typing import Optional, List, Dict, Any, Literal
from datetime import datetime


class ChatMessage(BaseModel):
    """聊天消息"""

    role: Literal["user", "assistant", "system"] = Field(..., description="消息角色")
    content: str = Field(..., description="消息内容")
    timestamp: datetime = Field(default_factory=datetime.now, description="消息时间")


class ConversationSession(BaseModel):
    """对话会话"""

    sessionId: str = Field(..., description="会话ID")
    userId: int = Field(..., description="用户ID")
    title: Optional[str] = Field(None, description="会话标题")
    messages: List[ChatMessage] = Field(default_factory=list, description="消息历史")
    context: Dict[str, Any] = Field(default_factory=dict, description="对话上下文")
    createdAt: datetime = Field(default_factory=datetime.now, description="创建时间")
    updatedAt: datetime = Field(default_factory=datetime.now, description="更新时间")


class ChatRequest(BaseModel):
    """聊天请求"""

    userId: int = Field(..., description="用户ID")
    message: str = Field(..., description="用户消息", min_length=1, max_length=5000)
    sessionId: Optional[str] = Field(None, description="会话ID，首次对话为空")
    context: Optional[Dict[str, Any]] = Field(None, description="额外上下文信息")


class ChatResponse(BaseModel):
    """聊天响应"""

    sessionId: str = Field(..., description="会话ID")
    message: str = Field(..., description="AI回复消息")
    role: Literal["assistant"] = Field(default="assistant", description="消息角色")
    timestamp: datetime = Field(default_factory=datetime.now, description="回复时间")
    suggestions: Optional[List[str]] = Field(None, description="建议的后续问题")
    requiresMedicalAttention: Optional[bool] = Field(None, description="是否需要就医")
    confidenceScore: Optional[float] = Field(None, description="置信度分数 (0-1)")
    modelUsed: str = Field(..., description="使用的模型")


class ConversationHistoryRequest(BaseModel):
    """获取对话历史请求"""

    userId: int = Field(..., description="用户ID")
    sessionId: str = Field(..., description="会话ID")


class ConversationListResponse(BaseModel):
    """对话列表响应"""

    sessions: List[ConversationSession] = Field(..., description="会话列表")
    total: int = Field(..., description="总会话数")


class FeedbackRequest(BaseModel):
    """反馈请求"""

    sessionId: str = Field(..., description="会话ID")
    messageId: Optional[str] = Field(None, description="消息ID")
    userId: int = Field(..., description="用户ID")
    rating: int = Field(..., ge=1, le=5, description="评分 1-5")
    comment: Optional[str] = Field(None, description="评论意见")
    helpful: Optional[bool] = Field(None, description="是否有帮助")


class FeedbackResponse(BaseModel):
    """反馈响应"""

    feedbackId: str = Field(..., description="反馈ID")
    message: str = Field(..., description="响应消息")
    timestamp: datetime = Field(default_factory=datetime.now)


class EndConversationRequest(BaseModel):
    """结束对话请求"""

    userId: int = Field(..., description="用户ID")
    sessionId: str = Field(..., description="会话ID")
    summary: Optional[str] = Field(None, description="对话总结")


class ConversationSummary(BaseModel):
    """对话总结"""

    sessionId: str = Field(..., description="会话ID")
    summary: str = Field(..., description="对话总结")
    keyTopics: List[str] = Field(..., description="关键话题")
    recommendations: List[str] = Field(..., description="主要建议")
    actionItems: List[str] = Field(..., description="行动建议")
    requiresFollowUp: bool = Field(..., description="是否需要后续跟进")
