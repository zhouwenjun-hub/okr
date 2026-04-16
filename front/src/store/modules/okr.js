import { getObjectives, createObjective, updateObjective, deleteObjective } from '@/api/objective'
import { getPeriods } from '@/api/period'
import { createKeyResult, updateKeyResult, deleteKeyResult } from '@/api/keyResult'

const state = {
  viewingUserId: null,
  currentOkrData: [],
  periods: [],
  currentPeriodId: null
}

const mutations = {
  SET_OKR_DATA(state, data) {
    state.currentOkrData = data
  },
  SET_VIEWING_USER(state, userId) {
    state.viewingUserId = userId
  },
  SET_PERIODS(state, periods) {
    state.periods = periods
  },
  SET_CURRENT_PERIOD(state, periodId) {
    state.currentPeriodId = periodId
    localStorage.setItem('currentPeriodId', periodId)
  }
}

const actions = {
  async loadPeriods({ commit, state }) {
    const res = await getPeriods()
    commit('SET_PERIODS', res.data)
    if (res.data.length > 0 && !state.currentPeriodId) {
      const activePeriod = res.data.find(p => p.status === 1) || res.data[0]
      commit('SET_CURRENT_PERIOD', activePeriod.id)
    }
    return res.data
  },

  switchPeriod({ commit, dispatch, rootGetters }, periodId) {
    commit('SET_CURRENT_PERIOD', periodId)
    const userId = rootGetters['user/effectiveUserId']
    if (userId) {
      dispatch('loadUserOkr', { userId, periodId })
      dispatch('comment/loadUserComments', { userId, periodId }, { root: true })
    }
  },

  async loadUserOkr({ commit }, { userId, periodId }) {
    const res = await getObjectives(periodId, userId)
    commit('SET_OKR_DATA', res.data)
    commit('SET_VIEWING_USER', userId)
  },

  async addObjective({ commit }, { title, periodId, superiorObjId }) {
    const res = await createObjective({ title, periodId, superiorObjId })
    return res.data
  },

  async editObjective({ commit }, { id, ...updates }) {
    const res = await updateObjective(id, updates)
    return res.data
  },

  async deleteObjective({ commit }, id) {
    await deleteObjective(id)
  },

  async addKr({ dispatch }, { objectiveId, title, weight }) {
    await createKeyResult(objectiveId, { title, weight })
  },

  async editKr({ dispatch }, { id, ...updates }) {
    await updateKeyResult(id, updates)
  },

  async deleteKr({ dispatch }, id) {
    await deleteKeyResult(id)
  },

  async editProgress({ dispatch }, payload) {
    if (payload.krId) {
      await updateKeyResult(payload.krId, { progress: payload.progress })
    } else {
      await updateObjective(payload.okrId, { progress: payload.progress })
    }
  },

  async editField({ dispatch }, payload) {
    if (payload.krId) {
      await updateKeyResult(payload.krId, { [payload.field]: payload.value })
    } else {
      await updateObjective(payload.okrId, { [payload.field]: payload.value })
    }
  }
}

const getters = {
  currentObjectives: (state) => state.currentOkrData,
  viewingUserId: (state) => state.viewingUserId,
  periods: (state) => state.periods,
  currentPeriod: (state) => state.periods.find(p => p.id === state.currentPeriodId) || null,
  currentPeriodId: (state) => state.currentPeriodId
}

export default { state, mutations, actions, getters }
