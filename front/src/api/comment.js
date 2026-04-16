import api from './index'

export function getComments(userId, periodId) {
  return api.get(`/api/users/${userId}/comments`, { params: { periodId } })
}

export function createComment(userId, data) {
  return api.post(`/api/users/${userId}/comments`, data)
}
