import {
  getDashboardOverview,
  getDashboardAttentionItems,
  getDashboardDistribution,
  getDashboardDetails
} from '@/api/dashboard'

const state = {
  overview: null,
  attentionItems: [],
  distribution: null,
  details: { list: [], total: 0, pageNum: 1, pageSize: 20 },
  filters: {
    periodId: null,
    deptId: null,
    personnelType: 'all',
    tab: 'department',
    keyword: '',
    pageNum: 1,
    pageSize: 20
  }
}

const mutations = {
  SET_OVERVIEW(state, data) {
    state.overview = data
  },
  SET_ATTENTION_ITEMS(state, items) {
    state.attentionItems = items
  },
  SET_DISTRIBUTION(state, data) {
    state.distribution = data
  },
  SET_DETAILS(state, data) {
    state.details = data
  },
  SET_FILTERS(state, partial) {
    Object.assign(state.filters, partial)
  },
  DISMISS_ATTENTION_ITEM(state, itemId) {
    const item = state.attentionItems.find(i => i.id === itemId)
    if (item) item.dismissed = true
  }
}

const actions = {
  async loadOverview({ commit, state }) {
    const { periodId, deptId, personnelType } = state.filters
    const res = await getDashboardOverview({ periodId, deptId, personnelType })
    commit('SET_OVERVIEW', res.data)
  },
  async loadAttentionItems({ commit, state }) {
    const { periodId } = state.filters
    const res = await getDashboardAttentionItems({ periodId })
    commit('SET_ATTENTION_ITEMS', res.data)
  },
  async loadDistribution({ commit, state }) {
    const { periodId, deptId } = state.filters
    const res = await getDashboardDistribution({ periodId, deptId })
    commit('SET_DISTRIBUTION', res.data)
  },
  async loadDetails({ commit, state }) {
    const { periodId, deptId, personnelType, tab, keyword, pageNum, pageSize } = state.filters
    const res = await getDashboardDetails({ periodId, deptId, personnelType, tab, keyword, pageNum, pageSize })
    commit('SET_DETAILS', res.data)
  },
  dismissAttentionItem({ commit }, itemId) {
    commit('DISMISS_ATTENTION_ITEM', itemId)
  },
  updateFilters({ commit, dispatch }, partial) {
    commit('SET_FILTERS', partial)
    dispatch('loadAllDashboard')
  },
  loadAllDashboard({ dispatch }) {
    return Promise.all([
      dispatch('loadOverview'),
      dispatch('loadAttentionItems'),
      dispatch('loadDistribution'),
      dispatch('loadDetails')
    ])
  }
}

const getters = {
  overview: state => state.overview,
  attentionItems: state => state.attentionItems,
  activeAttentionItems: state => state.attentionItems.filter(i => !i.dismissed),
  distribution: state => state.distribution,
  details: state => state.details,
  filters: state => state.filters
}

export default { state, mutations, actions, getters }
