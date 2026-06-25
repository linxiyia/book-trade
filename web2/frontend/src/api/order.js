import request from './request'

export function createOrder(data) {
  return request.post('/orders', data)
}

export function getOrders(params) {
  return request.get('/orders', { params })
}

export function getOrderDetail(id) {
  return request.get(`/orders/${id}`)
}

export function confirmOrder(id) {
  return request.put(`/orders/${id}/confirm`)
}

export function completeOrder(id) {
  return request.put(`/orders/${id}/complete`)
}

export function cancelOrder(id) {
  return request.put(`/orders/${id}/cancel`)
}

export function getAdminOrders(params) {
  return request.get('/admin/orders', { params })
}

export function deleteAdminOrder(id) {
  return request.delete(`/admin/orders/${id}`)
}
