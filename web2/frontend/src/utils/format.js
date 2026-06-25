/**
 * Format a date string to relative time or absolute format
 */
export function formatTime(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now - date
  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour
  const month = 30 * day

  if (diff < minute) return '刚刚'
  if (diff < hour) return Math.floor(diff / minute) + '分钟前'
  if (diff < day) return Math.floor(diff / hour) + '小时前'
  if (diff < month) return Math.floor(diff / day) + '天前'
  if (diff < 12 * month) return Math.floor(diff / month) + '个月前'

  return formatDate(dateStr)
}

/**
 * Format date to yyyy-MM-dd HH:mm
 */
export function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  const h = String(date.getHours()).padStart(2, '0')
  const min = String(date.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${d} ${h}:${min}`
}

/**
 * Format price with ¥ symbol
 */
export function formatPrice(price) {
  if (price == null) return '¥0.00'
  return '¥' + Number(price).toFixed(2)
}

/**
 * Get order status text
 */
export function getOrderStatusText(status) {
  const map = {
    0: '待确认',
    1: '已确认',
    2: '已完成',
    3: '已取消'
  }
  return map[status] || '未知'
}

/**
 * Get order status type (for el-tag)
 */
export function getOrderStatusType(status) {
  const map = {
    0: 'warning',
    1: 'primary',
    2: 'success',
    3: 'info'
  }
  return map[status] || 'info'
}

/**
 * Get book status text
 */
export function getBookStatusText(status) {
  const map = {
    0: '已下架',
    1: '在售',
    2: '已售出'
  }
  return map[status] || '未知'
}

/**
 * Get book status type
 */
export function getBookStatusType(status) {
  const map = {
    0: 'info',
    1: 'success',
    2: 'warning'
  }
  return map[status] || 'info'
}
