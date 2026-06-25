import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUnreadCount } from '@/api/message'

export const useMessageStore = defineStore('message', () => {
  const unreadCount = ref(0)

  async function fetchUnreadCount() {
    try {
      const data = await getUnreadCount()
      unreadCount.value = data || 0
    } catch {
      unreadCount.value = 0
    }
  }

  function $reset() {
    unreadCount.value = 0
  }

  return {
    unreadCount,
    fetchUnreadCount,
    $reset
  }
})
