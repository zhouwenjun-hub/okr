import { getUsers } from '@/api/user'

const state = {
  currentUser: JSON.parse(localStorage.getItem('user') || 'null'),
  allUsers: [],
  viewingUser: null
}

const mutations = {
  SET_ALL_USERS(state, users) {
    state.allUsers = users
  },
  SET_VIEWING_USER(state, user) {
    state.viewingUser = user
  }
}

const actions = {
  async loadUsers({ commit }) {
    const res = await getUsers()
    commit('SET_ALL_USERS', res.data)
    return res.data
  },

  async viewUser({ commit, dispatch, rootGetters }, userId) {
    const user = rootGetters['user/allUsers'].find(u => u.id === userId)
    commit('SET_VIEWING_USER', user)
    const periodId = rootGetters['okr/currentPeriodId']
    if (periodId) {
      dispatch('okr/loadUserOkr', { userId, periodId }, { root: true })
      dispatch('comment/loadUserComments', { userId, periodId }, { root: true })
    }
  },

  viewMyOkr({ commit, state, dispatch, rootGetters }) {
    commit('SET_VIEWING_USER', null)
    const user = state.currentUser
    if (user) {
      const periodId = rootGetters['okr/currentPeriodId']
      if (periodId) {
        dispatch('okr/loadUserOkr', { userId: user.id, periodId }, { root: true })
        dispatch('comment/loadUserComments', { userId: user.id, periodId }, { root: true })
      }
    }
  }
}

const getters = {
  currentUser: (state) => state.currentUser,
  allUsers: (state) => state.allUsers,
  viewingUser: (state) => state.viewingUser,
  isViewingOther: (state, getters, rootState, rootGetters) => {
    const viewingUserId = rootGetters['okr/viewingUserId']
    const currentUserId = state.currentUser ? state.currentUser.id : null
    return viewingUserId !== null && viewingUserId !== currentUserId
  },
  isOwnOkr: (state, getters) => !getters.isViewingOther,
  effectiveUserId: (state, getters, rootState, rootGetters) => {
    return rootGetters['okr/viewingUserId'] || (state.currentUser && state.currentUser.id)
  },
  currentSuperior: (state, getters) => {
    const user = getters.viewingUser || state.currentUser
    if (!user || !user.superiorId) return null
    return state.allUsers.find(u => u.id === user.superiorId) || null
  },
  currentSubordinates: (state, getters) => {
    const user = getters.viewingUser || state.currentUser
    if (!user) return []
    return state.allUsers.filter(u => u.superiorId === user.id)
  }
}

export default { state, mutations, actions, getters }
