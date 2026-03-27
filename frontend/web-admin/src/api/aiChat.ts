import request from '@/utils/request'

// AI聊天相关
export interface ChatMessage {
  id: string
  role: 'user' | 'assistant' | 'system'
  content: string
  timestamp: string
  status?: 'sending' | 'sent' | 'error'
}

export interface ChatSession {
  id: string
  title: string
  messages: ChatMessage[]
  createdAt: string
  updatedAt: string
}

export interface ChatRequest {
  message: string
  sessionId?: string
  context?: Record<string, any>
}

export interface ChatResponse {
  message: string
  sessionId: string
  suggestions?: string[]
  sources?: SourceInfo[]
}

export interface SourceInfo {
  id: string
  title: string
  url?: string
  excerpt: string
}

// 知识库相关
export interface KnowledgeArticle {
  id: string
  title: string
  category: string
  tags: string[]
  summary: string
  content: string
  author?: string
  publishedAt: string
  views: number
  likes: number
}

export interface KnowledgeCategory {
  id: string
  name: string
  icon: string
  articleCount: number
  description?: string
}

export interface KnowledgeNode {
  id: string
  label: string
  type: 'disease' | 'symptom' | 'treatment' | 'medication' | 'check'
  description?: string
}

export interface KnowledgeRelation {
  source: string
  target: string
  type: 'causes' | 'treats' | 'symptom_of' | 'prevents' | 'diagnoses'
  weight?: number
}

export const aiChatApi = {
  // 聊天相关
  async sendMessage(data: ChatRequest): Promise<ChatResponse> {
    return request({
      url: '/management/patients/chat/send',
      method: 'POST',
      data
    })
  },

  async createSession(): Promise<ChatSession> {
    return request({
      url: '/management/patients/chat/create',
      method: 'POST'
    })
  },

  async sendSessionMessage(sessionId: string, message: string): Promise<ChatSession> {
    return request({
      url: `/management/patients/chat/${encodeURIComponent(sessionId)}/message`,
      method: 'POST',
      params: { message }
    })
  },

  async confirmSearch(sessionId: string): Promise<ChatSession> {
    return request({
      url: `/management/patients/chat/${encodeURIComponent(sessionId)}/confirm`,
      method: 'POST'
    })
  },

  async resetSession(sessionId: string): Promise<ChatSession> {
    return request({
      url: `/management/patients/chat/${encodeURIComponent(sessionId)}/reset`,
      method: 'POST'
    })
  },

  async getSessions(): Promise<ChatSession[]> {
    return request({
      url: '/management/patients/chat/sessions',
      method: 'GET'
    })
  },

  async getSession(sessionId: string): Promise<ChatSession> {
    return request({
      url: `/management/patients/chat/sessions/${encodeURIComponent(sessionId)}`,
      method: 'GET'
    })
  },

  async deleteSession(sessionId: string): Promise<void> {
    return request({
      url: `/management/patients/chat/sessions/${encodeURIComponent(sessionId)}`,
      method: 'DELETE'
    })
  },

  // 语音转文字
  async transcribeAudio(audioBlob: Blob): Promise<{ text: string }> {
    const formData = new FormData()
    formData.append('audio', audioBlob)

    return request({
      url: '/ai/chat/transcribe',
      method: 'POST',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 文字转语音
  async synthesizeSpeech(text: string): Promise<Blob> {
    return request({
      url: '/ai/chat/synthesize',
      method: 'POST',
      data: { text },
      responseType: 'blob'
    })
  },

  // 知识库相关
  async getCategories(): Promise<KnowledgeCategory[]> {
    return request({
      url: '/ai/knowledge/categories',
      method: 'GET'
    })
  },

  async getArticles(params?: {
    category?: string
    keyword?: string
    tags?: string[]
    page?: number
    size?: number
  }): Promise<{ list: KnowledgeArticle[]; total: number }> {
    return request({
      url: '/ai/knowledge/articles',
      method: 'GET',
      params
    })
  },

  async getArticle(articleId: string): Promise<KnowledgeArticle> {
    return request({
      url: `/ai/knowledge/articles/${articleId}`,
      method: 'GET'
    })
  },

  async searchArticles(keyword: string, limit = 10): Promise<KnowledgeArticle[]> {
    return request({
      url: '/ai/knowledge/search',
      method: 'GET',
      params: { keyword, limit }
    })
  },

  // 知识图谱相关
  async getKnowledgeGraph(entityId?: string): Promise<{
    nodes: KnowledgeNode[]
    relations: KnowledgeRelation[]
  }> {
    return request({
      url: '/ai/knowledge/graph',
      method: 'GET',
      params: { entityId }
    })
  },

  async getEntityDetails(entityId: string): Promise<KnowledgeNode & {
    relatedEntities: KnowledgeNode[]
    relations: KnowledgeRelation[]
  }> {
    return request({
      url: `/ai/knowledge/entities/${entityId}`,
      method: 'GET'
    })
  },

  async searchEntities(keyword: string): Promise<KnowledgeNode[]> {
    return request({
      url: '/ai/knowledge/entities/search',
      method: 'GET',
      params: { keyword }
    })
  },

  // 获取推荐问题
  async getSuggestedQuestions(category?: string): Promise<string[]> {
    return request({
      url: '/ai/chat/suggestions',
      method: 'GET',
      params: { category }
    })
  }
}
