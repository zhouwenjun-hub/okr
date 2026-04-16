import api from './index'

export function getObjectives(periodId, userId) {
  return api.get('/api/periods/' + periodId + '/objectives', { params: { userId } })
}

export function createObjective(data) {
  return api.post('/api/objectives', data)
}

export function updateObjective(id, data) {
  return api.put(`/api/objectives/${id}`, data)
}

export function deleteObjective(id) {
  return api.delete(`/api/objectives/${id}`)
}
