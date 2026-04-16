import api from './index'

export function getDepartments() {
  return api.get('/api/departments')
}

export function getDepartmentTree() {
  return api.get('/api/departments/tree')
}

export function createDepartment(data) {
  return api.post('/api/departments', data)
}

export function updateDepartment(id, data) {
  return api.put(`/api/departments/${id}`, data)
}

export function deleteDepartment(id) {
  return api.delete(`/api/departments/${id}`)
}
