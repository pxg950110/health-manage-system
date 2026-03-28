<template>
  <view class="consult-page">
    <!-- 自定义导航栏 -->
    <view class="custom-navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="navbar-content">
        <view class="navbar-left" @click="goBack">
          <text class="back-arrow">&lt;</text>
        </view>
        <view class="navbar-title">
          <view class="title-icon">AI</view>
          <text class="title-text">AI 健康咨询</text>
        </view>
        <view class="navbar-right" @click="clearChat">
          <text class="action-text">清空</text>
        </view>
      </view>
      <!-- 在线状态栏 -->
      <view class="status-bar">
        <view class="status-dot"></view>
        <text class="status-text">AI助手在线 · 随时为您服务</text>
      </view>
    </view>

    <!-- 聊天消息区域 -->
    <scroll-view
      class="chat-container"
      scroll-y
      :scroll-into-view="scrollToView"
      scroll-with-animation
      :style="{ height: chatAreaHeight + 'px' }"
    >
      <!-- 日期分隔 -->
      <view class="date-divider">
        <text class="divider-text">{{ todayDate }}</text>
      </view>

      <!-- 消息列表 -->
      <view
        class="message-item"
        :id="'msg-' + index"
        v-for="(msg, index) in messageList"
        :key="index"
        :class="msg.role"
      >
        <!-- AI 消息气泡 -->
        <template v-if="msg.role === 'assistant'">
          <view class="message-avatar ai-avatar">
            <view class="avatar-badge">
              <text class="badge-text">AI</text>
            </view>
          </view>
          <view class="bubble-wrapper left">
            <view class="message-bubble ai-bubble">
              <text class="bubble-text">{{ msg.content }}</text>
            </view>
            <text class="message-time">{{ msg.time }}</text>
          </view>
        </template>

        <!-- 用户消息气泡 -->
        <template v-else>
          <view class="bubble-wrapper right">
            <text class="message-time">{{ msg.time }}</text>
            <view class="message-bubble user-bubble">
              <text class="bubble-text">{{ msg.content }}</text>
            </view>
          </view>
          <view class="message-avatar user-avatar">
            <image class="avatar-image" :src="userAvatar" mode="aspectFill"></image>
          </view>
        </template>
      </view>

      <!-- AI 正在输入 -->
      <view class="message-item assistant" v-if="isTyping">
        <view class="message-avatar ai-avatar">
          <view class="avatar-badge">
            <text class="badge-text">AI</text>
          </view>
        </view>
        <view class="bubble-wrapper left">
          <view class="message-bubble ai-bubble typing-bubble">
            <view class="typing-dots">
              <view class="dot dot1"></view>
              <view class="dot dot2"></view>
              <view class="dot dot3"></view>
            </view>
          </view>
        </view>
      </view>

      <!-- 底部占位 -->
      <view id="msg-bottom" style="height: 20rpx;"></view>
    </scroll-view>

    <!-- 快捷问题标签 -->
    <view class="quick-questions-section" v-if="showQuickQuestions">
      <scroll-view class="quick-scroll" scroll-x>
        <view class="quick-tags">
          <view
            class="quick-tag"
            v-for="(q, idx) in quickQuestions"
            :key="idx"
            @click="sendQuickQuestion(q)"
          >
            <text class="tag-icon">{{ q.icon }}</text>
            <text class="tag-text">{{ q.text }}</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 输入区域 -->
    <view class="input-section safe-area-inset-bottom">
      <view class="input-bar">
        <view class="input-wrapper">
          <input
            class="message-input"
            v-model="inputMessage"
            :maxlength="500"
            placeholder="请描述您的健康问题..."
            placeholder-class="input-placeholder"
            confirm-type="send"
            @confirm="sendMessage"
            :adjust-position="true"
            :focus="inputFocus"
          />
          <view class="input-count" v-if="inputMessage.length > 0">
            <text class="count-text">{{ inputMessage.length }}/500</text>
          </view>
        </view>
        <button
          class="send-button"
          :class="{ active: inputMessage.trim().length > 0 }"
          @click="sendMessage"
          :disabled="!inputMessage.trim() || isTyping"
        >
          <text class="send-text">发送</text>
        </button>
      </view>
      <!-- 免责声明 -->
      <view class="disclaimer">
        <text class="disclaimer-text">* AI回复仅供参考，不构成医疗诊断建议</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, nextTick, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import api from '@/services'

const userStore = useUserStore()

// 系统信息
const statusBarHeight = ref(0)
const chatAreaHeight = ref(0)

// 聊天数据
const messageList = ref([])
const inputMessage = ref('')
const isTyping = ref(false)
const currentSessionId = ref(null)
const scrollToView = ref('')
const inputFocus = ref(false)

// 用户头像
const userAvatar = computed(() => userStore.avatar)

// 是否显示快捷问题（只有欢迎消息时显示）
const showQuickQuestions = computed(() => messageList.value.length <= 1)

// 今日日期
const todayDate = computed(() => {
  const now = new Date()
  const month = now.getMonth() + 1
  const day = now.getDate()
  const weekDays = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
  return `${month}月${day}日 ${weekDays[now.getDay()]}`
})

// 快捷问题
const quickQuestions = [
  { icon: '🩺', text: '高血压如何控制' },
  { icon: '🩸', text: '血糖高怎么办' },
  { icon: '💊', text: '降压药注意事项' },
  { icon: '🏃', text: '适合老人的运动' },
  { icon: '🥗', text: '糖尿病饮食建议' },
  { icon: '😴', text: '失眠怎么调理' },
  { icon: '❤️', text: '心脏保健方法' },
  { icon: '🧠', text: '头痛可能的原因' }
]

// 发送消息
const sendMessage = async () => {
  const message = inputMessage.value.trim()
  if (!message || isTyping.value) return

  // 添加用户消息
  addMessage('user', message)
  inputMessage.value = ''

  // 显示AI正在输入
  isTyping.value = true
  await scrollToBottom()

  try {
    const response = await api.ai.chat(message, currentSessionId.value)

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
  inputMessage.value = question.text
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
  return new Promise((resolve) => {
    setTimeout(() => {
      const idx = messageList.value.length
      scrollToView.value = ''
      nextTick(() => {
        scrollToView.value = 'msg-bottom'
        resolve()
      })
    }, 100)
  })
}

// 返回上一页
const goBack = () => {
  uni.navigateBack({
    delta: 1
  })
}

// 清空聊天
const clearChat = () => {
  uni.showModal({
    title: '提示',
    content: '确定清空当前聊天记录吗？',
    success: (res) => {
      if (res.confirm) {
        messageList.value = []
        currentSessionId.value = null
        addMessage('assistant', '您好！我是您的AI健康助手。您可以向我咨询任何健康问题，我会尽力为您提供参考建议。')
      }
    }
  })
}

// 计算聊天区域高度
const calcChatHeight = () => {
  const sysInfo = uni.getSystemInfoSync()
  const windowHeight = sysInfo.windowHeight
  const navHeight = statusBarHeight.value + 44 + 30 // navbar + status bar
  const inputHeight = 120 // input area approx
  const quickHeight = showQuickQuestions.value ? 90 : 0
  chatAreaHeight.value = windowHeight - navHeight - inputHeight - quickHeight
}

onMounted(() => {
  // 获取系统信息
  const sysInfo = uni.getSystemInfoSync()
  statusBarHeight.value = sysInfo.statusBarHeight

  // 添加欢迎消息
  addMessage('assistant', '您好！我是您的AI健康助手。您可以向我咨询任何健康问题，我会尽力为您提供参考建议。\n\n以下是一些常见问题，您可以直接点击：')

  // 计算聊天区域高度
  setTimeout(() => {
    calcChatHeight()
  }, 200)
})
</script>

<style lang="scss" scoped>
.consult-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #F0F2F5;
}

/* ========== 自定义导航栏 ========== */
.custom-navbar {
  background: linear-gradient(135deg, #4F95FF 0%, #6BA8FF 100%);
  flex-shrink: 0;

  .navbar-content {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 88rpx;
    padding: 0 24rpx;
  }

  .navbar-left {
    width: 80rpx;
    height: 60rpx;
    display: flex;
    align-items: center;
    justify-content: flex-start;

    .back-arrow {
      font-size: 40rpx;
      color: #FFFFFF;
      font-weight: 300;
    }
  }

  .navbar-title {
    display: flex;
    align-items: center;
    gap: 12rpx;

    .title-icon {
      width: 44rpx;
      height: 44rpx;
      border-radius: 10rpx;
      background: rgba(255, 255, 255, 0.3);
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 22rpx;
      font-weight: bold;
      color: #FFFFFF;
    }

    .title-text {
      font-size: 34rpx;
      font-weight: 600;
      color: #FFFFFF;
    }
  }

  .navbar-right {
    width: 80rpx;
    display: flex;
    align-items: center;
    justify-content: flex-end;

    .action-text {
      font-size: 26rpx;
      color: rgba(255, 255, 255, 0.85);
    }
  }

  .status-bar {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 8rpx 0 16rpx;
    gap: 10rpx;

    .status-dot {
      width: 14rpx;
      height: 14rpx;
      border-radius: 50%;
      background: #52C41A;
      box-shadow: 0 0 8rpx rgba(82, 196, 26, 0.6);
      animation: pulse 2s ease-in-out infinite;
    }

    .status-text {
      font-size: 22rpx;
      color: rgba(255, 255, 255, 0.8);
    }
  }
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* ========== 聊天消息区域 ========== */
.chat-container {
  flex: 1;
  padding: 0 24rpx;
  overflow-y: auto;
}

.date-divider {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 30rpx 0 20rpx;

  .divider-text {
    font-size: 22rpx;
    color: #BBB;
    background: #E8EBF0;
    padding: 6rpx 24rpx;
    border-radius: 20rpx;
  }
}

.message-item {
  display: flex;
  margin-bottom: 32rpx;
  align-items: flex-start;

  &.user {
    flex-direction: row-reverse;
  }

  &.assistant {
    flex-direction: row;
  }
}

/* 头像 */
.message-avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  flex-shrink: 0;

  &.ai-avatar {
    background: linear-gradient(135deg, #6BA8FF, #4F95FF);
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 4rpx 12rpx rgba(79, 149, 255, 0.3);

    .avatar-badge {
      width: 100%;
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;

      .badge-text {
        font-size: 24rpx;
        font-weight: bold;
        color: #FFFFFF;
      }
    }
  }

  &.user-avatar {
    overflow: hidden;
    box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);

    .avatar-image {
      width: 100%;
      height: 100%;
    }
  }
}

/* 气泡包装 */
.bubble-wrapper {
  max-width: 520rpx;
  display: flex;
  flex-direction: column;
  padding: 0 16rpx;

  &.left {
    align-items: flex-start;
  }

  &.right {
    align-items: flex-end;
  }

  .message-time {
    font-size: 20rpx;
    color: #BBB;
    margin-top: 8rpx;
    padding: 0 8rpx;
  }
}

/* 消息气泡 */
.message-bubble {
  padding: 24rpx 28rpx;
  border-radius: 24rpx;
  position: relative;
  word-break: break-all;

  &.ai-bubble {
    background: #FFFFFF;
    border-top-left-radius: 8rpx;
    box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);

    .bubble-text {
      font-size: 28rpx;
      line-height: 1.7;
      color: #333;
    }
  }

  &.user-bubble {
    background: linear-gradient(135deg, #4F95FF 0%, #5B9FFF 100%);
    border-top-right-radius: 8rpx;
    box-shadow: 0 4rpx 16rpx rgba(79, 149, 255, 0.3);

    .bubble-text {
      font-size: 28rpx;
      line-height: 1.7;
      color: #FFFFFF;
    }
  }

  &.typing-bubble {
    padding: 28rpx 36rpx;
  }
}

/* 输入中动画 */
.typing-dots {
  display: flex;
  align-items: center;
  gap: 10rpx;

  .dot {
    width: 14rpx;
    height: 14rpx;
    border-radius: 50%;
    background: #CCC;

    &.dot1 {
      animation: bounce 1.4s ease-in-out infinite;
    }
    &.dot2 {
      animation: bounce 1.4s ease-in-out 0.2s infinite;
    }
    &.dot3 {
      animation: bounce 1.4s ease-in-out 0.4s infinite;
    }
  }
}

@keyframes bounce {
  0%, 60%, 100% {
    transform: translateY(0);
    background: #CCC;
  }
  30% {
    transform: translateY(-14rpx);
    background: #4F95FF;
  }
}

/* ========== 快捷问题标签 ========== */
.quick-questions-section {
  flex-shrink: 0;
  background: #FFFFFF;
  border-top: 1rpx solid #F0F0F0;
  padding: 20rpx 0;

  .quick-scroll {
    white-space: nowrap;
  }

  .quick-tags {
    display: inline-flex;
    flex-wrap: nowrap;
    padding: 0 24rpx;
    gap: 16rpx;
  }

  .quick-tag {
    display: inline-flex;
    align-items: center;
    gap: 8rpx;
    padding: 16rpx 28rpx;
    background: #F5F9FF;
    border: 1rpx solid #D6E8FF;
    border-radius: 40rpx;
    flex-shrink: 0;

    .tag-icon {
      font-size: 26rpx;
    }

    .tag-text {
      font-size: 24rpx;
      color: #4F95FF;
      white-space: nowrap;
    }

    &:active {
      background: #E0EEFF;
      transform: scale(0.97);
    }
  }
}

/* ========== 输入区域 ========== */
.input-section {
  flex-shrink: 0;
  background: #FFFFFF;
  border-top: 1rpx solid #E8E8E8;
  padding: 16rpx 24rpx 12rpx;

  .input-bar {
    display: flex;
    align-items: center;
    gap: 16rpx;
  }

  .input-wrapper {
    flex: 1;
    position: relative;
    background: #F5F6FA;
    border-radius: 40rpx;
    padding: 0 28rpx;
    min-height: 72rpx;
    display: flex;
    align-items: center;

    .message-input {
      flex: 1;
      font-size: 28rpx;
      color: #333;
      height: 72rpx;
      line-height: 72rpx;
    }

    .input-placeholder {
      color: #BBB;
      font-size: 28rpx;
    }

    .input-count {
      margin-left: 12rpx;
      flex-shrink: 0;

      .count-text {
        font-size: 20rpx;
        color: #CCC;
      }
    }
  }

  .send-button {
    width: 120rpx;
    height: 72rpx;
    border-radius: 36rpx;
    background: #D9D9D9;
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;
    flex-shrink: 0;
    transition: all 0.3s;
    padding: 0;

    &::after {
      border: none;
    }

    .send-text {
      font-size: 28rpx;
      color: #FFFFFF;
      font-weight: 500;
    }

    &.active {
      background: linear-gradient(135deg, #4F95FF, #6BA8FF);
      box-shadow: 0 4rpx 12rpx rgba(79, 149, 255, 0.3);
    }

    &[disabled] {
      opacity: 0.7;
    }
  }

  .disclaimer {
    text-align: center;
    padding-top: 8rpx;

    .disclaimer-text {
      font-size: 20rpx;
      color: #CCC;
    }
  }
}

/* 安全区域 */
.safe-area-inset-bottom {
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}
</style>
