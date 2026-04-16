import { login as loginApi, getMe } from '@/api/auth'

const state = {
  token: localStorage.getItem('token') || null,
  currentUser: JSON.parse(localStorage.getItem('user') || 'null')
}

const mutations = {
  SET_TOKEN(state, token) {
    state.token = token
    localStorage.setItem('token', token)
  },
  SET_CURRENT_USER(state, user) {
    state.currentUser = user
    localStorage.setItem('user', JSON.stringify(user))
  },
  CLEAR_AUTH(state) {
    state.token = null
    state.currentUser = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }
}

const actions = {
  async login({ commit }, { username, password }) {
    const res = await loginApi({ username, password })
    const { token, user } = res.data
    commit('SET_TOKEN', token)
    commit('SET_CURRENT_USER', user)
    return user
  },

  async fetchMe({ commit }) {
    const res = await getMe()
    commit('SET_CURRENT_USER', res.data)
    return res.data
  },

  logout({ commit }) {
    commit('CLEAR_AUTH')
  }
}

const getters = {
  isAuthenticated: (state) => !!state.token,
  isAdmin: (state) => state.currentUser && state.currentUser.isAdmin,
  currentUser: (state) => state.currentUser
}

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
}
