import request from './request'

export function getUserTransactions(year) {
  return request.get('/stats/user/transactions', { params: { year } })
}

export function getUserCategories() {
  return request.get('/stats/user/categories')
}

export function getAdminOverview() {
  return request.get('/admin/stats/overview')
}

export function getAdminTransactions(year) {
  return request.get('/admin/stats/transactions', { params: { year } })
}

export function getAdminCategories() {
  return request.get('/admin/stats/categories')
}

export function getAdminUsersStats(year) {
  return request.get('/admin/stats/users', { params: { year } })
}
