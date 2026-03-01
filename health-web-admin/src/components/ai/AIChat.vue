<template>
  <div class="ai-chat">
    <div class="chat-header">
      <div class="header-info">
        <el-icon class="ai-icon"><ChatDotRound /></el-icon>
        <div class="header-text">
          <h3>智能健康助手</h3>
          <span class="status-text">{{ connectionStatus }}</span>
        </div>
      </div>
      <div class="header-actions">
        <el-button text @click="clearChat">
          <el-icon><Delete /></el-icon>
        </el-button>
        <el-button text @click="toggleVoice" :type="isVoiceEnabled ? 'primary' : ''">
          <el-icon><Microphone /></el-icon>
        </el-button>
      </div>
    </div>

    <div ref="messagesContainer" class="chat-messages">
      <div
        v-for="(msg, index) in messages"
        :key="index"
        :class="['message', `message--${msg.role}`]"
      >
        <div class="message-avatar">
          <el-avatar v-if="msg.role === 'assistant'" :icon="ChatDotRound" />
          <el-avatar v-else src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
        </div>
        <div class="message-content">
          <div class="message-bubble" v-html="msg.content"></div>
          <div class="message-time">{{ formatTime(msg.timestamp) }}</div>
        </div>
      </div>

      <div v-if="isTyping" class="message message--assistant">
        <div class="message-avatar">
          <el-avatar :icon="ChatDotRound" />
        </div>
        <div class="message-content">
          <div class="typing-indicator">
            <span></span>
            <span></span>
            <span></span>
          </div>
        </div>
      </div>

      <div v-if="messages.length === 0" class="chat-welcome">
        <el-icon class="welcome-icon"><ChatDotRound /></el-icon>
        <h3>您好！我是智能健康助手</h3>
        <p>我可以帮您：</p>
        <div class="suggestion-chips">
          <el-tag
            v-for="suggestion in suggestions"
            :key="suggestion"
            @click="sendMessage(suggestion)"
          >
            {{ suggestion }}
          </el-tag>
        </div>
      </div>
    </div>

    <div class="chat-input">
      <div v-if="isRecording" class="voice-recording">
        <el-icon class="recording-icon" color="#f56c6c"><Microphone /></el-icon>
        <span>正在录音...</span>
        <el-button size="small" @click="stopRecording">停止</el-button>
      </div>
      <el-input
        v-else
        v-model="inputMessage"
        type="textarea"
        :rows="2"
        placeholder="输入您的问题..."
        @keydown.enter.exact="handleSend"
      />
      <div class="input-actions">
        <el-button text @click="toggleVoice" :disabled="!supportsVoice">
          <el-icon><Microphone /></el-icon>
        </el-button>
        <el-button type="primary" :loading="isSending" @click="handleSend">
          发送
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { ChatDotRound, Delete, Microphone } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

interface Message {
  role: 'user' | 'assistant' | 'system'
  content: string
  timestamp: number
}

const props = defineProps<{
  patientId?: number
}>()

const messages = ref<Message[]>([])
const inputMessage = ref('')
const isSending = ref(false)
const isTyping = ref(false)
const isRecording = ref(false)
const isVoiceEnabled = ref(false)

const messagesContainer = ref<HTMLElement>()

const suggestions = [
  '什么是高血压？',
  '如何控制血糖？',
  '推荐的运动方式',
  '健康饮食建议'
]

const connectionStatus = computed(() => {
  return '在线'
})

const supportsVoice = computed(() => {
  return 'webkitSpeechRecognition' in window || 'SpeechRecognition' in window
})

async function handleSend() {
  const message = inputMessage.value.trim()
  if (!message || isSending.value) return

  // 添加用户消息
  messages.value.push({
    role: 'user',
    content: message,
    timestamp: Date.now()
  })

  inputMessage.value = ''
  isSending.value = true
  isTyping.value = true

  await scrollToBottom()

  // 模拟AI响应
  setTimeout(async () => {
    const response = await getAIResponse(message)
    isTyping.value = false
    isSending.value = false

    messages.value.push({
      role: 'assistant',
      content: response,
      timestamp: Date.now()
    })

    await scrollToBottom()
  }, 1000 + Math.random() * 2000)
}

async function getAIResponse(question: string): Promise<string> {
  // 简单的规则匹配响应
  const responses: Record<string, string> = {
    '高血压': '高血压是指血压持续升高的一种疾病。正常成人血压应小于120/80mmHg。如果是高血压患者，建议：1)按时服药 2)低盐饮食 3)适量运动 4)定期监测血压。',
    '血糖': '血糖控制是糖尿病管理的关键。空腹血糖正常值是3.9-6.1mmol/L，餐后2小时应小于7.8mmol/L。建议：1)控制碳水化合物摄入 2)规律运动 3)定期监测 4)遵医嘱用药。',
    '运动': '推荐的健康运动包括：1)有氧运动：散步、慢跑、游泳（每周150分钟）2)力量训练：每周2-3次 3)柔韧性训练：拉伸、瑜伽。运动时应循序渐进，避免剧烈运动。',
    '饮食': '健康饮食建议：1)多吃蔬菜水果（每天5份）2)选择全谷物 3)适量摄入优质蛋白 4)限制加工食品 5)控制盐、糖、油摄入 6)足量饮水'
  }

  for (const [key, value] of Object.entries(responses)) {
    if (question.includes(key)) {
      return value
    }
  }

  return '感谢您的提问。作为智能健康助手，我可以为您提供健康知识、疾病预防、用药指导等方面的建议。请问有什么具体的健康问题需要咨询吗？'
}

function sendMessage(text: string) {
  inputMessage.value = text
  handleSend()
}

function clearChat() {
  messages.value = []
}

function toggleVoice() {
  if (isRecording.value) {
    stopRecording()
  } else if (!isVoiceEnabled.value) {
    isVoiceEnabled.value = true
    ElMessage.success('语音输入已启用')
  } else {
    startRecording()
  }
}

function startRecording() {
  if (!supportsVoice.value) {
    ElMessage.warning('您的浏览器不支持语音输入')
    return
  }

  isRecording.value = true
  // TODO: 实现语音识别
}

function stopRecording() {
  isRecording.value = false
}

async function scrollToBottom() {
  await nextTick()
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

function formatTime(timestamp: number): string {
  const date = new Date(timestamp)
  return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

onMounted(() => {
  scrollToBottom()
})

onBeforeUnmount(() => {
  // 清理资源
})
</script>

<style scoped>
.ai-chat {
  display: flex;
  flex-direction: column;
  height: 600px;
  background: #fff;
  border-radius: 12px;
  border: 1px solid #e4e7ed;
  overflow: hidden;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #e4e7ed;
  background: #f5f7fa;
}

.header-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.ai-icon {
  font-size: 24px;
  color: #409eff;
}

.header-text h3 {
  margin: 0;
  font-size: 16px;
  color: #303133;
}

.status-text {
  font-size: 12px;
  color: #67c23a;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.message--user {
  flex-direction: row-reverse;
}

.message-content {
  max-width: 70%;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 12px;
  word-break: break-word;
  line-height: 1.5;
}

.message--user .message-bubble {
  background: #409eff;
  color: #fff;
}

.message--assistant .message-bubble {
  background: #f5f7fa;
  color: #303133;
}

.message-time {
  font-size: 11px;
  color: #909399;
  margin-top: 4px;
}

.message--user .message-time {
  text-align: right;
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
  background: #f5f7fa;
  border-radius: 12px;
  width: fit-content;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  background: #909399;
  border-radius: 50%;
  animation: typing 1.4s infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
  }
  30% {
    transform: translateY(-10px);
  }
}

.chat-welcome {
  text-align: center;
  padding: 40px 20px;
}

.welcome-icon {
  font-size: 64px;
  color: #409eff;
  margin-bottom: 16px;
}

.chat-welcome h3 {
  margin: 0 0 8px;
  color: #303133;
}

.chat-welcome p {
  color: #909399;
  margin-bottom: 20px;
}

.suggestion-chips {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 8px;
}

.suggestion-chips .el-tag {
  cursor: pointer;
}

.chat-input {
  border-top: 1px solid #e4e7ed;
  padding: 12px 16px;
  background: #fff;
}

.voice-recording {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #fef0f0;
  border-radius: 8px;
}

.recording-icon {
  animation: pulse 1s infinite;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}
</style>
