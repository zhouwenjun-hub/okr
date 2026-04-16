import Vue from 'vue'
import Vuex from 'vuex'
import auth from './modules/auth'
import user from './modules/user'
import okr from './modules/okr'
import comment from './modules/comment'
import alignment from './modules/alignment'
import department from './modules/department'
import dashboard from './modules/dashboard'

Vue.use(Vuex)

export default new Vuex.Store({
  modules: {
    auth: { namespaced: true, ...auth },
    user: { namespaced: true, ...user },
    okr: { namespaced: true, ...okr },
    comment: { namespaced: true, ...comment },
    alignment: { namespaced: true, ...alignment },
    department: { namespaced: true, ...department },
    dashboard: { namespaced: true, ...dashboard }
  }
})
