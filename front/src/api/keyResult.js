import api from './index'

export function getKeyResults(objectiveId) {
  return api.get(`/api/objectives/${objectiveId}/key-results`)
}

export function createKeyResult(objectiveId, data) {
  return api.post(`/api/objectives/${objectiveId}/key-results`, data)
}

export function updateKeyResult(id, data) {
  return api.put(`/api/key-results/${id}`, data)
}

export function deleteKeyResult(id) {
  return api.delete(`/api/key-results/${id}`)
}
