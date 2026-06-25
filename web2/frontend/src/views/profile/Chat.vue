<template>
  <div class="chat-page">
    <div class="chat-container">
      <!-- Left Panel: Conversation List -->
      <div class="chat-left">
        <div class="left-header">
          <h3 class="left-title">消息聊天</h3>
        </div>
        <div class="conversation-list" v-loading="convLoading">
          <div
            v-for="conv in conversations"
            :key="conv.conversationId"
            class="conversation-item"
            :class="{ 'is-active': conv.conversationId === activeConvId }"
            @click="selectConversation(conv)"
          >
            <el-avatar :size="40" :icon="UserFilled" />
            <div class="conv-info">
              <div class="conv-top">
                <span class="conv-name">{{ conv.targetUserName || '用户' }}</span>
                <span class="conv-time">{{ formatConvTime(conv.lastTime) }}</span>
              </div>
              <div class="conv-bottom">
                <span class="conv-book" v-if="conv.bookTitle">{{ conv.bookTitle }}</span>
                <span class="conv-preview">{{ conv.lastMessage || '暂无消息' }}</span>
              </div>
            </div>
            <el-badge
              v-if="conv.unreadCount"
              :value="conv.unreadCount"
              class="conv-badge"
            />
          </div>
          <el-empty v-if="!convLoading && conversations.length === 0" description="暂无对话" :image-size="60" />
        </div>
      </div>

      <!-- Right Panel: Chat Detail -->
      <div class="chat-right">
        <template v-if="activeConv">
          <!-- Header -->
          <div class="chat-header">
            <div class="chat-header-left">
              <el-avatar :size="32" :icon="UserFilled" />
              <div class="chat-header-info">
                <span class="chat-header-name">{{ activeConv.targetUserName || '用户' }}</span>
                <span class="chat-header-book" v-if="activeConv.bookTitle">关于：{{ activeConv.bookTitle }}</span>
              </div>
            </div>
          </div>

          <!-- Messages -->
          <div class="chat-messages" ref="msgContainer" v-loading="msgLoading">
            <div
              v-for="msg in messages"
              :key="msg.id"
              class="message-row"
              :class="{ 'is-mine': msg.senderId === myUserId }"
            >
              <div class="message-bubble">
                <img v-if="isImage(msg.content)" :src="msg.content" class="bubble-image" />
                <div v-else class="bubble-text">{{ msg.content }}</div>
                <div class="bubble-time">{{ formatMsgTime(msg.createTime) }}</div>
              </div>
            </div>
            <el-empty v-if="!msgLoading && messages.length === 0" description="暂无消息，发送第一条消息吧" :image-size="60" />
          </div>

          <!-- Input -->
          <div class="chat-input">
            <input type="file" accept="image/*" ref="fileInput" style="display:none" @change="handleImageSelect" />
            <el-input
              v-model="inputText"
              type="textarea"
              :rows="3"
              placeholder="输入消息..."
              @keydown.enter.exact.prevent="handleSend"
              resize="none"
            />
            <div class="input-actions">
              <el-button circle :icon="Plus" @click="fileInput.click()" />
              <span class="input-hint">Enter 发送</span>
              <el-button
                type="primary"
                @click="handleSend"
                :loading="sending"
                :disabled="!inputText.trim()"
              >发送</el-button>
            </div>
          </div>
        </template>

        <!-- No conversation selected -->
        <div v-else class="chat-empty">
          <el-empty description="选择左侧对话开始聊天" :image-size="100" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { UserFilled, Plus } from '@element-plus/icons-vue'
import { getConversations, getMessages as getChatMessages, sendMessage, sendImageMessage } from '@/api/chat'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const myUserId = ref(userStore.userId)

// Conversations
const conversations = ref([])
const convLoading = ref(false)
const activeConvId = ref(null)
const activeConv = ref(null)

// Messages
const messages = ref([])
const msgLoading = ref(false)
const msgContainer = ref(null)

// Input
const inputText = ref('')
const sending = ref(false)
const fileInput = ref(null)

// Polling
let pollTimer = null

// Fetch conversation list
async function fetchConversations() {
  convLoading.value = true
  try {
    const data = await getConversations()
    conversations.value = Array.isArray(data) ? data : (data.records || [])
  } catch {
    conversations.value = []
  } finally {
    convLoading.value = false
  }
}

// Select a conversation
async function selectConversation(conv) {
  activeConvId.value = conv.conversationId
  activeConv.value = conv
  await fetchMessages()
  scrollToBottom()
}

// Fetch messages for active conversation
async function fetchMessages() {
  if (!activeConvId.value) return
  msgLoading.value = true
  try {
    const data = await getChatMessages(activeConvId.value, { page: 1, size: 100 })
    messages.value = Array.isArray(data) ? data : (data.records || [])
  } catch {
    messages.value = []
  } finally {
    msgLoading.value = false
  }
}

// Send a message
async function handleSend() {
  const text = inputText.value.trim()
  if (!text || !activeConvId.value) return
  sending.value = true
  try {
    await sendMessage(activeConvId.value, text)
    inputText.value = ''
    await fetchMessages()
    scrollToBottom()
    // Refresh conversation list to update last message
    fetchConversations()
  } catch {
    // error handled by interceptor
  } finally {
    sending.value = false
  }
}

// Auto-scroll to bottom
function scrollToBottom() {
  nextTick(() => {
    if (msgContainer.value) {
      msgContainer.value.scrollTop = msgContainer.value.scrollHeight
    }
  })
}

// Format conversation time
function formatConvTime(timeStr) {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now - date
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'

  const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  const msgDay = new Date(date.getFullYear(), date.getMonth(), date.getDate())
  if (msgDay.getTime() === today.getTime()) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }

  const yesterday = new Date(today.getTime() - 86400000)
  if (msgDay.getTime() === yesterday.getTime()) {
    return '昨天'
  }

  return (date.getMonth() + 1) + '/' + date.getDate()
}

// Handle image selection for upload
async function handleImageSelect(event) {
  const file = event.target.files[0]
  if (!file || !activeConvId.value) return
  sending.value = true
  try {
    const result = await sendImageMessage(activeConvId.value, file)
    inputText.value = ''
    event.target.value = ''
    await fetchMessages()
    scrollToBottom()
    fetchConversations()
  } catch {
    ElMessage.error('图片发送失败')
  } finally {
    sending.value = false
  }
}

function isImage(content) {
  return content && (content.startsWith('/uploads/') || content.match(/\.(jpg|jpeg|png|gif|webp)$/i))
}

// Format message time
function formatMsgTime(timeStr) {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

// Polling
function startPolling() {
  stopPolling()
  pollTimer = setInterval(() => {
    fetchConversations()
    if (activeConvId.value) {
      fetchMessages()
    }
  }, 10000)
}

function stopPolling() {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

onMounted(() => {
  fetchConversations()
  startPolling()
})

onUnmounted(() => {
  stopPolling()
})
</script>

<style scoped>
.chat-page {
  display: flex;
  flex-direction: column;
  height: calc(100vh - var(--navbar-height) - 100px);
  min-height: 500px;
}

.chat-container {
  display: flex;
  flex: 1;
  background: var(--color-bg-white);
  border-radius: var(--radius-base);
  box-shadow: var(--shadow-base);
  overflow: hidden;
}

/* Left Panel */
.chat-left {
  width: 320px;
  border-right: 1px solid var(--color-border-light);
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.left-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--color-border-light);
}

.left-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.conversation-list {
  flex: 1;
  overflow-y: auto;
}

.conversation-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 20px;
  cursor: pointer;
  transition: background 0.2s;
  border-bottom: 1px solid var(--color-border-light);
}

.conversation-item:hover {
  background: var(--color-bg);
}

.conversation-item.is-active {
  background: var(--color-primary-lighter);
}

.conv-info {
  flex: 1;
  min-width: 0;
}

.conv-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.conv-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.conv-time {
  font-size: 11px;
  color: var(--color-text-placeholder);
  flex-shrink: 0;
}

.conv-bottom {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.conv-book {
  font-size: 12px;
  color: var(--color-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.conv-preview {
  font-size: 12px;
  color: var(--color-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.conv-badge {
  flex-shrink: 0;
}

/* Right Panel */
.chat-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 20px;
  border-bottom: 1px solid var(--color-border-light);
}

.chat-header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.chat-header-info {
  display: flex;
  flex-direction: column;
}

.chat-header-name {
  font-size: 15px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.chat-header-book {
  font-size: 12px;
  color: var(--color-primary);
}

.chat-messages {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background: var(--color-bg);
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message-row {
  display: flex;
  max-width: 70%;
}

.message-row.is-mine {
  align-self: flex-end;
}

.message-row:not(.is-mine) {
  align-self: flex-start;
}

.message-bubble {
  padding: 10px 14px;
  border-radius: 12px;
  word-break: break-all;
  position: relative;
}

.message-row.is-mine .message-bubble {
  background: var(--color-primary);
  color: #fff;
  border-bottom-right-radius: 4px;
}

.message-row.is-mine .bubble-time {
  color: rgba(255, 255, 255, 0.7);
}

.message-row:not(.is-mine) .message-bubble {
  background: #fff;
  color: var(--color-text-primary);
  border-bottom-left-radius: 4px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.message-row:not(.is-mine) .bubble-time {
  color: var(--color-text-placeholder);
}

.bubble-image {
  max-width: 200px;
  max-height: 200px;
  border-radius: 8px;
  cursor: pointer;
}

.bubble-text {
  font-size: 14px;
  line-height: 1.6;
  white-space: pre-wrap;
}

.bubble-time {
  font-size: 11px;
  margin-top: 4px;
  text-align: right;
}

/* Input */
.chat-input {
  padding: 12px 20px;
  border-top: 1px solid var(--color-border-light);
}

.chat-input :deep(.el-textarea__inner) {
  resize: none;
  border-radius: 8px;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}

.input-hint {
  font-size: 12px;
  color: var(--color-text-placeholder);
}

.chat-empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* Responsive */
@media (max-width: 768px) {
  .chat-container {
    flex-direction: column;
  }

  .chat-left {
    width: 100%;
    max-height: 40%;
    border-right: none;
    border-bottom: 1px solid var(--color-border-light);
  }

  .chat-right {
    flex: 1;
  }

  .message-row {
    max-width: 85%;
  }
}
</style>
