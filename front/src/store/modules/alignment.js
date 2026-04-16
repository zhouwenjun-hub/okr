import { setAlignment, removeAlignment, getAlignmentTree } from '@/api/alignment'

const state = {
  alignmentTree: null
}

const mutations = {
  SET_ALIGNMENT_TREE(state, tree) {
    state.alignmentTree = tree
  }
}

const actions = {
  async addAlignment({ dispatch }, { objectiveId, superiorObjId }) {
    await setAlignment(objectiveId, superiorObjId)
  },

  async removeAlignment({ dispatch }, { objectiveId }) {
    await removeAlignment(objectiveId)
  },

  async loadAlignmentTree({ commit }, { userId, periodId }) {
    const res = await getAlignmentTree(periodId, userId)
    commit('SET_ALIGNMENT_TREE', res.data)
  }
}

const getters = {
  alignmentTree: (state) => state.alignmentTree
}

export default { state, mutations, actions, getters }
