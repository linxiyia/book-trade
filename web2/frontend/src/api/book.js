import request from './request'

export function getBooks(params) {
  return request.get('/books', { params })
}

export function getBookDetail(id) {
  return request.get(`/books/${id}`)
}

export function createBook(formData) {
  return request.post('/books', formData)
}

export function updateBook(id, formData) {
  return request.put(`/books/${id}`, formData)
}

export function changeBookStatus(id, status) {
  return request.put(`/books/${id}/status`, { status })
}

export function getMyBooks(params) {
  return request.get('/books/my', { params })
}

// Admin book APIs
export function getAdminBooks(params) {
  return request.get('/admin/books', { params })
}

export function adminChangeBookStatus(id, status) {
  return request.put(`/admin/books/${id}/status`, { status })
}

export function deleteAdminBook(id) {
  return request.delete(`/admin/books/${id}`)
}
