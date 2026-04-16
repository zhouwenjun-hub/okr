import api from './index'

export function getUsers() {
  return api.get('/api/users')
}

export function getUserById(id) {
  return api.get(`/api/users/${id}`)
}

export function getSubordinates(id) {
  return api.get(`/api/users/${id}/subordinates`)
}

export function getSuperior(id) {
  return api.get(`/api/users/${id}/superior`)
}

export function createUser(data) {
  return api.post('/api/users', data)
}

export function updateUser(id, data) {
  return api.put(`/api/users/${id}`, data)
}

export function getUndepartedUsers(params) {
  return api.get('/api/users/undeparted', { params })
}
