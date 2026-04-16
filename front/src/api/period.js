import api from './index'

export function getPeriods() {
  return api.get('/api/periods')
}

export function getPeriodById(id) {
  return api.get(`/api/periods/${id}`)
}

export function createPeriod(data) {
  return api.post('/api/periods', data)
}

export function updatePeriod(id, data) {
  return api.put(`/api/periods/${id}`, data)
}

export function archivePeriod(id) {
  return api.put(`/api/periods/${id}/archive`)
}
