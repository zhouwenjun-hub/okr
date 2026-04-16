import api from './index'

export function getDashboardOverview(params) {
  return api.get('/api/dashboard/overview', { params })
}

export function getDashboardAttentionItems(params) {
  return api.get('/api/dashboard/attention-items', { params })
}

export function getDashboardDistribution(params) {
  return api.get('/api/dashboard/distribution', { params })
}

export function getDashboardDetails(params) {
  return api.get('/api/dashboard/details', { params })
}

export function dismissAttentionItem(id) {
  return api.put(`/api/dashboard/attention-items/${id}/dismiss`)
}
