import { getComments, createComment } from '@/api/comment'

const state = {
  currentComments: []
}

const mutations = {
  SET_COMMENTS(state, comments) {
    state.currentComments = comments
  }
}

const actions = {
  async loadUserComments({ commit }, { userId, periodId }) {
    const res = await getComments(userId, periodId)
    commit('SET_COMMENTS', res.data)
  },

  async submitComment({ dispatch, rootGetters }, { targetUserId, content, periodId }) {
    await createComment(targetUserId, { content, periodId })
    // 重新加载评论列表
    dispatch('loadUserComments', { userId: targetUserId, periodId })
  }
}

export default { state, mutations, actions }
