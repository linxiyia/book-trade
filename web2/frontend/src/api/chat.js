import request from './request'

// Get conversation list
export function getConversations() {
  return request.get('/chat/conversations')
}

// Get messages in a conversation
export function getMessages(conversationId, params) {
  return request.get(`/chat/conversations/${conversationId}/messages`, { params })
}

// Send a message
export function sendMessage(conversationId, content) {
  return request.post(`/chat/conversations/${conversationId}/messages`, { content })
}

// Send an image message (multipart)
export function sendImageMessage(conversationId, file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post(`/chat/conversations/${conversationId}/messages/image`, formData)
}

// Start or get conversation with a user about a book
export function startConversation(bookId, targetUserId) {
  return request.post('/chat/conversations', { bookId, targetUserId })
}
