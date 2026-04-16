import api from './index'

export function setAlignment(objectiveId, superiorObjId) {
  return api.put(`/api/objectives/${objectiveId}/alignment`, { superiorObjId })
}

export function removeAlignment(objectiveId) {
  return api.delete(`/api/objectives/${objectiveId}/alignment`)
}

export function getAlignmentTree(periodId, userId) {
  return api.get('/api/periods/' + periodId + '/alignment-tree', { params: { userId } })
}
