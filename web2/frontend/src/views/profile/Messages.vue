<template>
  <div class="messages-page">
    <div class="page-card">
      <div class="card-header">
        <h3 class="card-title">消息通知</h3>
        <el-button type="primary" size="small" @click="handleMarkAllRead" :loading="markingAll">
          全部标为已读
        </el-button>
      </div>

      <!-- Type Tabs -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="系统消息" name="system" />
        <el-tab-pane label="订单消息" name="order" />
        <el-tab-pane label="未读" name="unread" />
      </el-tabs>

      <!-- Loading -->
      <el-skeleton v-if="loading" :rows="6" animated />

      <!-- Empty -->
      <el-empty v-else-if="list.length === 0" description="暂无消息" :image-size="80" />

      <!-- Message List -->
      <div v-else class="message-list">
        <div
          v-for="msg in list"
          :key="msg.id"
          class="message-item"
          :class="{ 'is-unread': !msg.isRead, 'is-expanded': msg.expanded }"
          @click="toggleMessage(msg)"
        >
          <div class="msg-header">
            <div class="msg-left">
              <span class="msg-dot" v-if="!msg.isRead"></span>
              <span class="msg-type">
                <el-tag
                  :type="msg.type === 0 ? 'primary' : 'warning'"
                  size="small"
                  effect="plain"
                >
                  {{ msg.type === 0 ? '系统' : '订单' }}
                </el-tag>
              </span>
              <span class="msg-title">{{ msg.title }}</span>
            </div>
            <span class="msg-time">{{ formatTime(msg.createTime) }}</span>
          </div>

          <div v-if="msg.expanded" class="msg-content">
            <div class="msg-content-text">{{ msg.content }}</div>
            <div class="msg-content-time">发送时间：{{ formatDate(msg.createTime) }}</div>
          </div>
        </div>
      </div>

      <!-- Pagination -->
      <div v-if="list.length > 0" class="pagination-wrap">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @current-change="fetchMessages"
          @size-change="fetchMessages"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { getMessages, markRead, markAllRead } from '@/api/message'
import { useMessageStore } from '@/stores/message'
import { formatTime, formatDate } from '@/utils/format'
import { ElMessage } from 'element-plus'

const messageStore = useMessageStore()

const activeTab = ref('all')
const list = ref([])
const loading = ref(false)
const markingAll = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

function handleTabChange() {
  currentPage.value = 1
  fetchMessages()
}

async function fetchMessages() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }
    if (activeTab.value === 'unread') {
      params.isRead = 0
    } else if (activeTab.value === 'system') {
      params.type = 0
    } else if (activeTab.value === 'order') {
      params.type = 1
    }
    const data = await getMessages(params)
    list.value = (data.records || []).map(msg => ({
      ...msg,
      expanded: false
    }))
    total.value = data.total || 0
  } catch {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function toggleMessage(msg) {
  msg.expanded = !msg.expanded

  // If opening an unread message, mark as read
  if (!msg.isRead && msg.expanded) {
    try {
      await markRead(msg.id)
      msg.isRead = true
      // Refresh unread count via store
      messageStore.fetchUnreadCount()
    } catch {
      // ignore errors on mark read
    }
  }
}

async function handleMarkAllRead() {
  markingAll.value = true
  try {
    await markAllRead()
    list.value.forEach(msg => {
      msg.isRead = true
    })
    messageStore.fetchUnreadCount()
    ElMessage.success('已全部标为已读')
  } catch {
    // error handled by interceptor
  } finally {
    markingAll.value = false
  }
}

onMounted(() => {
  fetchMessages()
})

onUnmounted(() => {
  // Refresh unread count when leaving
  messageStore.fetchUnreadCount()
})
</script>

<style scoped>
.messages-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-card {
  background: var(--color-bg-white);
  border-radius: var(--radius-base);
  padding: 24px;
  box-shadow: var(--shadow-base);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--color-border-light);
  margin-bottom: 20px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
}

/* Message List */
.message-list {
  display: flex;
  flex-direction: column;
}

.message-item {
  padding: 14px 16px;
  border-bottom: 1px solid var(--color-border-light);
  cursor: pointer;
  transition: background 0.2s;
}

.message-item:hover {
  background: var(--color-bg);
}

.message-item:last-child {
  border-bottom: none;
}

.message-item.is-expanded {
  background: var(--color-bg);
}

.msg-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.msg-left {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  min-width: 0;
}

.msg-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--color-danger);
  flex-shrink: 0;
}

.msg-type {
  flex-shrink: 0;
}

.msg-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.message-item.is-unread .msg-title {
  font-weight: 600;
}

.msg-time {
  font-size: 12px;
  color: var(--color-text-placeholder);
  flex-shrink: 0;
  white-space: nowrap;
}

/* Expanded content */
.msg-content {
  margin-top: 12px;
  padding: 12px 16px;
  background: var(--color-bg-white);
  border-radius: var(--radius-small);
  border: 1px solid var(--color-border-light);
}

.msg-content-text {
  font-size: 14px;
  color: var(--color-text-regular);
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-all;
}

.msg-content-time {
  font-size: 12px;
  color: var(--color-text-placeholder);
  margin-top: 10px;
  text-align: right;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

@media (max-width: 768px) {
  .page-card {
    padding: 16px;
  }

  .msg-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 6px;
  }

  .msg-time {
    font-size: 11px;
  }
}
</style>
