import request from './request'

export function getCartList(params) {
  return request.get('/cart', { params })
}

export function addToCart(bookId) {
  return request.post('/cart', { bookId })
}

export function removeFromCart(id) {
  return request.delete(`/cart/${id}`)
}

export function clearCart() {
  return request.delete('/cart')
}
