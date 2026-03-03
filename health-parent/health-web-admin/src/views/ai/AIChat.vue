<template>
  <main-layout>
    <div class="ai-chat">
      <div class="chat-container">
        <div class="chat-messages" ref="messagesRef">
          <div
            v-for="msg in messages"
            :key="msg.id"
            class="message-item"
            :class="[msg.role === 'user' ? 'is-user' : 'is-ai']"
          >
            <div class="message-avatar">
              <el-avatar v-if="msg.role === 'user'" :size="36">
                {{ userStore.userInfo?.realName?.[0] || 'U' }}
              </el-avatar>
              <el-icon v-else :size="24" color="#409eff"><ChatDotRound /></el-icon>
            </div>
            <div class="message-content">
              <div class="message-bubble">{{ msg.content }}</div>
              <div class="message-time">{{ msg.time }}</div>
            </div>
          </div>
          <div v-if="isTyping" class="message-item is-ai">
            <div class="message-avatar">
              <el-icon :size="24" color="#409eff"><ChatDotRound /></el-icon>
            </div>
            <div class="message-content">
              <div class="typing-indicator">
                <span></span>
                <span></span>
                <span></span>
              </div>
            </div>
          </div>
        </div>
        <div class="chat-input">
          <el-input
            v-model="inputText"
            type="textarea"
            :rows="2"
            placeholder="请输入您的问题..."
            @keydown.enter.exact="sendMessage"
          />
          <div class="input-actions">
            <el-button circle @click="handleVoiceInput">
              <el-icon><Microphone /></el-icon>
            </el-button>
            <el-button type="primary" circle @click="sendMessage">
              <el-icon><Promotion /></el-icon>
            </el-button>
          </div>
        </div>
      </div>

      <!-- 知识库侧边栏 -->
      <div class="knowledge-sidebar">
        <div class="sidebar-header">
          <span>常用问题</span>
        </div>
        <div class="quick-questions">
          <div
            v-for="q in quickQuestions"
            :key="q.id"
            class="question-item"
            @click="handleQuickQuestion(q)"
          >
            <el-icon><QuestionFilled /></el-icon>
            <span>{{ q.question }}</span>
          </div>
        </div>
      </div>
    </div>
  </main-layout>
</template>

<script setup lang="ts">
import { ref, reactive, nextTick } from 'vue'
import MainLayout from '@/components/layout/MainLayout.vue'
import { useUserStore } from '@/stores/user'
import { ChatDotRound, Microphone, Promotion, QuestionFilled } from '@element-plus/icons-vue'

const userStore = useUserStore()

const messagesRef = ref()
const inputText = ref('')
const isTyping = ref(false)

const messages = ref([
  {
    id: 1,
    role: 'ai',
    content: '您好，我是健康智能助手。我可以帮您解答关于健康、疾病、用药等方面的问题。请问有什么可以帮助您的？',
    time: '09:00'
  }
])

const quickQuestions = ref([
  { id: 1, question: '高血压患者饮食需要注意什么？' },
  { id: 2, question: '糖尿病的运动建议是什么？' },
  { id: 3, question: '血压多少算正常范围？' },
  { id: 4, question: '如何正确测量血压？' }
])

function sendMessage() {
  if (!inputText.value.trim()) return

  // 添加用户消息
  messages.value.push({
    id: Date.now(),
    role: 'user',
    content: inputText.value,
    time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  })

  const userQuestion = inputText.value
  inputText.value = ''

  // 滚动到底部
  nextTick(() => {
    messagesRef.value?.scrollTo({ top: messagesRef.value.scrollHeight, behavior: 'smooth' })
  })

  // 模拟AI回复
  isTyping.value = true
  setTimeout(() => {
    isTyping.value = false
    messages.value.push({
      id: Date.now(),
      role: 'ai',
      content: getAIResponse(userQuestion),
      time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
    })
    nextTick(() => {
      messagesRef.value?.scrollTo({ top: messagesRef.value.scrollHeight, behavior: 'smooth' })
    })
  }, 1000)
}

function getAIResponse(question: string): string {
  // 模拟AI回复
  const responses: Record<string, string> = {
    '高血压': '高血压患者饮食应注意：1.低盐饮食，每日食盐摄入不超过6克；2.多吃新鲜蔬菜水果；3.减少高脂肪食物；4.戒烟限酒；5.控制体重。',
    '糖尿病': '糖尿病的运动建议：1.每周至少150分钟中等强度有氧运动；2.选择快走、游泳、骑车等运动；3.避免空腹运动；4.运动时随身携带糖果以防低血糖。',
    '血压': '正常血压范围：收缩压（高压）90-120 mmHg，舒张压（低压）60-80 mmHg。高血压：收缩压≥140 mmHg 和/或 舒张压≥90 mmHg。',
    '测量': '正确测量血压的方法：1.静坐休息5分钟；2.手臂与心脏同高；3.使用合适尺寸的袖带；4.保持安静环境；5.测量时不要说话。'
  }

  for (const [key, value] of Object.entries(responses)) {
    if (question.includes(key)) {
      return value
    }
  }

  return '感谢您的提问。根据我的知识库，我建议您咨询专业医生获取更准确的医疗建议。您还可以尝试查看我们的健康知识库获取更多信息。'
}

function handleQuickQuestion(q: any) {
  inputText.value = q.question
  sendMessage()
}

function handleVoiceInput() {
  // 语音输入功能
  if ('webkitSpeechRecognition' in window) {
    const recognition = new (window as any).webkitSpeechRecognition()
    recognition.lang = 'zh-CN'
    recognition.start()
    recognition.onresult = (event: any) => {
      inputText.value = event.results[0][0].transcript
    }
  } else {
    alert('您的浏览器不支持语音输入')
  }
}
</script>

<style lang="scss" scoped>
.ai-chat {
  display: flex;
  gap: 20px;
  height: calc(100vh - 120px);

  .chat-container {
    flex: 1;
    display: flex;
    flex-direction: column;
    background-color: #fff;
    border-radius: $border-radius-base;
    box-shadow: $box-shadow-base;
    overflow: hidden;

    .chat-messages {
      flex: 1;
      padding: 20px;
      overflow-y: auto;

      .message-item {
        display: flex;
        gap: 12px;
        margin-bottom: 20px;

        &.is-ai {
          .message-avatar {
            width: 36px;
            height: 36px;
            border-radius: 50%;
            background-color: rgba(64, 158, 255, 0.1);
            display: flex;
            align-items: center;
            justify-content: center;
          }
        }

        &.is-user {
          flex-direction: row-reverse;

          .message-bubble {
            background-color: $primary-color;
            color: #fff;
          }
        }

        .message-content {
          max-width: 70%;

          .message-bubble {
            padding: 12px 16px;
            background-color: $bg-page;
            border-radius: 8px;
            word-break: break-word;
          }

          .message-time {
            font-size: 12px;
            color: $text-placeholder;
            margin-top: 4px;
          }
        }

        &.is-user .message-time {
          text-align: right;
        }
      }

      .typing-indicator {
        padding: 12px 16px;
        background-color: $bg-page;
        border-radius: 8px;
        display: flex;
        gap: 4px;

        span {
          width: 8px;
          height: 8px;
          border-radius: 50%;
          background-color: $text-placeholder;
          animation: typing 1.4s infinite ease-in-out both;

          &:nth-child(1) { animation-delay: -0.32s; }
          &:nth-child(2) { animation-delay: -0.16s; }
        }
      }
    }

    @keyframes typing {
      0%, 80%, 100% { transform: scale(0); }
      40% { transform: scale(1); }
    }

    .chat-input {
      padding: 16px;
      border-top: 1px solid $border-lighter;

      .input-actions {
        display: flex;
        justify-content: flex-end;
        gap: 12px;
        margin-top: 12px;
      }
    }
  }

  .knowledge-sidebar {
    width: 280px;
    background-color: #fff;
    border-radius: $border-radius-base;
    box-shadow: $box-shadow-base;
    padding: 16px;

    .sidebar-header {
      font-size: 16px;
      font-weight: 500;
      color: $text-primary;
      margin-bottom: 16px;
      padding-bottom: 12px;
      border-bottom: 1px solid $border-lighter;
    }

    .quick-questions {
      .question-item {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 12px;
        border-radius: $border-radius-base;
        cursor: pointer;
        transition: background-color 0.3s;

        &:hover {
          background-color: $bg-page;
        }
      }
    }
  }
}
</style>
