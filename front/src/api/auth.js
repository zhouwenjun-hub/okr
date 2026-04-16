import api from './index'

export function login(data) {
  return api.post('/api/auth/login', data)
}

export function getMe() {
  return api.get('/api/auth/me')
}
