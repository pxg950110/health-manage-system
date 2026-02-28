<template>
  <view class="consult-page">
    <!-- 聊天区域 -->
    <scroll-view class="chat-container" scroll-y :scroll-into-view="scrollToView" scroll-with-animation>
      <view
        class="message-item"
        :id="'msg-' + index"
        v-for="(msg, index) in messageList"
        :key="index"
        :class="msg.role"
      >
        <!-- AI 消息 -->
        <template v-if="msg.role === 'assistant'">
          <view class="message-avatar ai">
            <text class="avatar-icon">🤖</text>
          </view>
          <view class="message-content">
            <text class="message-text">{{ msg.content }}</text>
            <text class="message-time">{{ msg.time }}</text>
          </view>
        </template>

        <!-- 用户消息 -->
        <template v-else>
          <view class="message-content">
            <text class="message-text">{{ msg.content }}</text>
            <text class="message-time">{{ msg.time }}</text>
          </view>
          <view class="message-avatar user">
            <image class="avatar-image" :src="userAvatar" mode="aspectFill"></image>
          </view>
        </template>
      </view>

      <!-- 输入中状态 -->
      <view class="message-item assistant" v-if="isTyping">
        <view class="message-avatar ai">
          <text class="avatar-icon">🤖</text>
        </view>
        <view class="message-content typing">
          <view class="typing-indicator">
            <text class="dot"></text>
            <text class="dot"></text>
            <text class="dot"></text>
          </view>
        </view>
      </view>
    </scroll-view>

    <!-- 快捷问题 -->
    <scroll-view class="quick-questions" scroll-x v-if="messageList.length <= 1">
      <view
        class="question-item"
        v-for="q in quickQuestions"
        :key="q"
        @click="sendQuickQuestion(q)"
      >
        {{ q }}
      </view>
    </scroll-view>

    <!-- 输入区域 -->
    <view class="input-area">
      <view class="input-wrapper">
        <textarea
          class="message-input"
          v-model="inputMessage"
          :auto-height="true"
          :maxlength="500"
          placeholder="请输入您的问题..."
          @confirm="sendMessage"
        />
        <button
          class="send-btn"
          :class="{ disabled: !inputMessage.trim() }"
          @click="sendMessage"
        >
          <text class="send-icon">发送</text>
        </button>
      </view>
    </view>

    <!-- 健康提示 -->
    <view class="health-notice">
      <text class="notice-icon">ℹ️</text>
      <text class="notice-text">AI 咨询仅供参考，如有不适请及时就医</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, nextTick, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import api from '@/services'

const userStore = useUserStore()

const messageList = ref([])
const inputMessage = ref('')
const isTyping = ref(false)
const currentSessionId = ref(null)
const scrollToView = ref('')

const userAvatar = computed(() => userStore.avatar)

// 快捷问题
const quickQuestions = [
  '高血压患者饮食注意事项',
  '如何有效控制血糖',
  '正常的血压范围是多少',
  '适合老年人的运动方式',
  '如何预防心血管疾病',
  '体重管理的方法'
]

// 发送消息
const sendMessage = async () => {
  const message = inputMessage.value.trim()
  if (!message) return

  // 添加用户消息
  addMessage('user', message)
  inputMessage.value = ''

  // 显示输入中状态
  isTyping.value = true
  scrollToBottom()

  try {
    const response = await api.ai.chat(message, currentSessionId.value)

    // 隐藏输入中状态
    isTyping.value = false

    // 保存会话ID
    if (response.sessionId) {
      currentSessionId.value = response.sessionId
    }

    // 添加AI回复
    addMessage('assistant', response.reply || response.content || '抱歉，我没有理解您的问题，请换个方式描述。')
  } catch (error) {
    isTyping.value = false
    addMessage('assistant', '网络连接失败，请稍后重试。')
  }
}

// 发送快捷问题
const sendQuickQuestion = (question) => {
  inputMessage.value = question
  sendMessage()
}

// 添加消息
const addMessage = (role, content) => {
  const now = new Date()
  const time = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`

  messageList.value.push({
    role,
    content,
    time
  })

  nextTick(() => {
    scrollToBottom()
  })
}

// 滚动到底部
const scrollToBottom = () => {
  const index = messageList.value.length - 1
  scrollToView.value = `msg-${index}`
}

onMounted(() => {
  // 添加欢迎消息
  addMessage('assistant', '您好！我是您的AI健康助手，有什么健康问题可以帮您解答？')
})
</script>

<style lang="scss" scoped>
.consult-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #F8F9FA;
}

.chat-container {
  flex: 1;
  padding: 30rpx;
  overflow-y: auto;
}

.message-item {
  display: flex;
  margin-bottom: 30rpx;

  &.user {
    flex-direction: row-reverse;

    .message-content {
      align-items: flex-end;
      background: #4F95FF;
      margin-left: 20rpx;
      margin-right: 0;

      .message-text {
        color: #FFFFFF;
      }

      .message-time {
        color: rgba(255, 255, 255, 0.8);
      }
    }
  }

  &.assistant {
    flex-direction: row;

    .message-content {
      background: #FFFFFF;
      margin-right: 20rpx;
      margin-left: 0;

      &.typing {
        padding: 24rpx 30rpx;
      }
    }
  }

  .message-avatar {
    width: 72rpx;
    height: 72rpx;
    border-radius: 50%;
    flex-shrink: 0;

    &.ai {
      background: linear-gradient(135deg, #6BA8FF 0%, #4F95FF 100%);
      display: flex;
      align-items: center;
      justify-content: center;

      .avatar-icon {
        font-size: 36rpx;
      }
    }

    &.user {
      overflow: hidden;

      .avatar-image {
        width: 100%;
        height: 100%;
      }
    }
  }

  .message-content {
    max-width: 500rpx;
    padding: 20rpx 24rpx;
    border-radius: 20rpx;
    display: flex;
    flex-direction: column;

    .message-text {
      font-size: 28rpx;
      line-height: 1.6;
      color: #333;
      word-break: break-all;
    }

    .message-time {
      font-size: 22rpx;
      color: #CCC;
      margin-top: 8rpx;
      align-self: flex-end;
    }
  }
}

.typing-indicator {
  display: flex;
  gap: 8rpx;
  padding: 12rpx 0;

  .dot {
    width: 12rpx;
    height: 12rpx;
    background: #CCC;
    border-radius: 50%;
    animation: typing 1.4s infinite ease-in-out both;

    &:nth-child(1) { animation-delay: -0.32s; }
    &:nth-child(2) { animation-delay: -0.16s; }
  }
}

@keyframes typing {
  0%, 80%, 100% {
    transform: scale(0.8);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

.quick-questions {
  padding: 0 30rpx 20rpx;
  white-space: nowrap;

  .question-item {
    display: inline-block;
    padding: 16rpx 24rpx;
    background: #FFFFFF;
    border-radius: 30rpx;
    font-size: 26rpx;
    color: #4F95FF;
    margin-right: 16rpx;
    border: 1rpx solid #4F95FF;
  }
}

.input-area {
  padding: 20rpx 30rpx;
  background: #FFFFFF;
  border-top: 1rpx solid #E8E8E8;

  .input-wrapper {
    display: flex;
    align-items: flex-end;
    background: #F8F9FA;
    border-radius: 24rpx;
    padding: 12rpx;

    .message-input {
      flex: 1;
      min-height: 44rpx;
      max-height: 200rpx;
      padding: 12rpx 16rpx;
      font-size: 28rpx;
      line-height: 1.5;
    }

    .send-btn {
      width: 80rpx;
      height: 60rpx;
      background: #4F95FF;
      color: #FFFFFF;
      border-radius: 16rpx;
      font-size: 26rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      border: none;
      flex-shrink: 0;
      margin-left: 12rpx;

      &.disabled {
        background: #CCC;
      }

      &::after {
        border: none;
      }
    }
  }
}

.health-notice {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16rpx 30rpx;
  background: #FFF8F0;
  border-top: 1rpx solid #E8E8E8;

  .notice-icon {
    font-size: 24rpx;
    margin-right: 8rpx;
  }

  .notice-text {
    font-size: 22rpx;
    color: #FAAD14;
  }
}
</style>
