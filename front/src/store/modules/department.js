import { getDepartments, getDepartmentTree } from '@/api/department'

const state = {
  departments: [],      // 扁平列表
  departmentTree: null  // 树形结构
}

const mutations = {
  SET_DEPARTMENTS(state, list) {
    state.departments = list
  },
  SET_DEPARTMENT_TREE(state, tree) {
    state.departmentTree = tree
  }
}

const actions = {
  async loadDepartments({ commit }) {
    const res = await getDepartments()
    commit('SET_DEPARTMENTS', res.data)
    return res.data
  },
  async loadDepartmentTree({ commit }) {
    const res = await getDepartmentTree()
    commit('SET_DEPARTMENT_TREE', res.data)
    return res.data
  }
}

const getters = {
  departments: state => state.departments,
  departmentTree: state => state.departmentTree,
  // 按 deptId 分组用户
  usersByDept: (state, getters, rootState, rootGetters) => {
    const allUsers = rootGetters['user/allUsers']
    const map = {}
    // 按部门分组
    state.departments.forEach(dept => {
      map[dept.id] = {
        dept,
        users: []
      }
    })
    // 未分配部门
    map['unassigned'] = {
      dept: { id: null, name: '未分配部门' },
      users: []
    }
    allUsers.forEach(user => {
      if (user.deptId && map[user.deptId]) {
        map[user.deptId].users.push(user)
      } else {
        map['unassigned'].users.push(user)
      }
    })
    // 按 sortOrder 排序部门，过滤掉没有用户的未分配部门
    const result = []
    state.departments
      .slice()
      .sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0))
      .forEach(dept => {
        if (map[dept.id] && map[dept.id].users.length > 0) {
          result.push(map[dept.id])
        }
      })
    // 最后追加未分配部门（有员工时）
    if (map['unassigned'].users.length > 0) {
      result.push(map['unassigned'])
    }
    return result
  }
}

export default { state, mutations, actions, getters }
