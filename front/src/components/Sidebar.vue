<template>
  <aside class="sidebar">
    <div class="search-box">
      <span class="search-icon">🔍</span>
      <input type="text" class="search-input" placeholder="搜索员工" v-model="searchQuery">
    </div>
    <div class="section-title">我的 OKR</div>
    <div class="user-card" :class="{ active: !isViewingOther }" @click="viewMyOkr">
      <div class="user-avatar-small" :style="{ background: (currentUser && currentUser.color) || '#3370ff' }">{{ (currentUser && currentUser.avatar) || 'U' }}</div>
      <div class="user-info"><div class="user-name">{{ (currentUser && currentUser.displayName) || '' }}</div><div class="user-role">{{ (currentUser && currentUser.role) || '' }}</div></div>
    </div>
    <div class="section-title">上级 OKR</div>
    <template v-if="superior">
      <div class="user-card" :class="{ active: isViewingOther && viewingUserId === superior.id }" v-show="matchSearch(superior)" @click="viewUser(superior.id)">
        <div class="user-avatar-small" :style="{ background: superior.color }">{{ superior.avatar }}</div>
        <div class="user-info"><div class="user-name">{{ superior.displayName }}</div><div class="user-role">{{ superior.role }}</div></div>
      </div>
    </template>
    <template v-else>
      <div class="user-card disabled" style="opacity: 0.5; cursor: default;">
        <div class="user-avatar-small" style="background: #bbb;">-</div>
        <div class="user-info"><div class="user-name">暂无上级</div><div class="user-role">已是最高层级</div></div>
      </div>
    </template>
    <div class="section-title">直属下级</div>
    <template v-if="subordinates.length > 0">
      <div v-for="sub in subordinates" :key="sub.id" class="user-card"
           :class="{ active: isViewingOther && viewingUserId === sub.id }" v-show="matchSearch(sub)" @click="viewUser(sub.id)">
        <div class="user-avatar-small" :style="{ background: sub.color }">{{ sub.avatar }}</div>
        <div class="user-info"><div class="user-name">{{ sub.displayName }}</div><div class="user-role">{{ sub.role }}</div></div>
      </div>
    </template>
    <template v-else>
      <div class="user-card disabled" style="opacity: 0.5; cursor: default;">
        <div class="user-avatar-small" style="background: #bbb;">-</div>
        <div class="user-info"><div class="user-name">暂无下级</div><div class="user-role"></div></div>
      </div>
    </template>

    <!-- 按部门分组的员工列表 -->
    <div class="section-title">部门员工</div>
    <div v-for="group in filteredDeptGroups" :key="group.dept.id || 'unassigned'" class="dept-group">
      <div class="dept-header" @click="toggleDept(group.dept.id || 'unassigned')">
        <span class="dept-arrow" :class="{ expanded: isDeptExpanded(group.dept.id || 'unassigned') }">▶</span>
        <span class="dept-name">{{ group.dept.name }}</span>
        <span class="dept-count">{{ group.users.length }}</span>
      </div>
      <div v-show="isDeptExpanded(group.dept.id || 'unassigned')" class="dept-users">
        <div v-for="emp in group.users" :key="emp.id" class="user-card"
             :class="{ active: isViewingOther && viewingUserId === emp.id }" v-show="matchSearch(emp)" @click="viewUser(emp.id)">
          <div class="user-avatar-small" :style="{ background: emp.color }">{{ emp.avatar }}</div>
          <div class="user-info"><div class="user-name">{{ emp.displayName }}</div><div class="user-role">{{ emp.role }}</div></div>
        </div>
      </div>
    </div>
  </aside>
</template>

<script>
import { mapGetters, mapActions } from 'vuex'

export default {
  name: 'Sidebar',
  data() {
    return {
      searchQuery: '',
      expandedDepts: JSON.parse(localStorage.getItem('expandedDepts') || '{}')
    }
  },
  computed: {
    ...mapGetters('auth', ['currentUser']),
    ...mapGetters('user', ['allUsers', 'currentSuperior', 'currentSubordinates', 'isViewingOther', 'viewingUser']),
    ...mapGetters('okr', ['viewingUserId']),
    ...mapGetters('department', ['usersByDept']),
    superior() { return this.currentSuperior },
    subordinates() { return this.currentSubordinates },
    filteredDeptGroups() {
      if (!this.searchQuery) return this.usersByDept
      const q = this.searchQuery.toLowerCase()
      return this.usersByDept.filter(group => {
        return group.users.some(u => this.matchSearch(u))
      })
    }
  },
  watch: {
    expandedDepts: {
      handler(val) {
        localStorage.setItem('expandedDepts', JSON.stringify(val))
      },
      deep: true
    }
  },
  methods: {
    ...mapActions('user', ['viewUser', 'viewMyOkr']),
    matchSearch(user) {
      if (!this.searchQuery) return true
      const q = this.searchQuery.toLowerCase()
      return (user.displayName || '').toLowerCase().includes(q) || (user.role || '').toLowerCase().includes(q)
    },
    isDeptExpanded(deptId) {
      // 默认展开，除非明确设为 false
      return this.expandedDepts[deptId] !== false
    },
    toggleDept(deptId) {
      this.$set(this.expandedDepts, deptId, !this.isDeptExpanded(deptId))
    }
  }
}
</script>

<style scoped>
.sidebar {
  position: fixed; left: 0; top: 60px;
  width: 280px; height: calc(100vh - 60px);
  background: #fff; border-right: 1px solid #e5e7eb;
  overflow-y: auto; padding: 20px;
}
.search-box { position: relative; margin-bottom: 24px; }
.search-input {
  width: 100%; padding: 10px 12px 10px 36px;
  border: 1px solid #e5e7eb; border-radius: 6px;
  font-size: 14px; outline: none; transition: all 0.3s;
}
.search-input:focus { border-color: #3370ff; box-shadow: 0 0 0 3px rgba(51,112,255,0.1); }
.search-icon { position: absolute; left: 12px; top: 50%; transform: translateY(-50%); color: #999; }
.section-title { font-size: 14px; font-weight: 600; color: #999; margin: 20px 0 12px; padding: 0 8px; }
.user-card {
  display: flex; align-items: center; gap: 12px;
  padding: 10px 12px; border-radius: 8px; cursor: pointer; transition: all 0.3s;
}
.user-card:hover { background: #f5f7fa; }
.user-card.active { background: #e8f1ff; }
.user-avatar-small {
  width: 40px; height: 40px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-weight: 500; font-size: 14px;
}
.user-info { flex: 1; }
.user-name { font-size: 14px; font-weight: 500; margin-bottom: 2px; }
.user-role { font-size: 12px; color: #999; }

/* 部门分组样式 */
.dept-group { margin-bottom: 2px; }
.dept-header {
  display: flex; align-items: center; gap: 6px;
  padding: 8px 10px; cursor: pointer; border-radius: 6px;
  font-size: 13px; font-weight: 500; color: #333;
  transition: background 0.2s;
}
.dept-header:hover { background: #f5f7fa; }
.dept-arrow {
  font-size: 10px; color: #999; transition: transform 0.2s;
  display: inline-block; width: 14px; text-align: center;
}
.dept-arrow.expanded { transform: rotate(90deg); }
.dept-name { flex: 1; }
.dept-count {
  font-size: 11px; color: #999; background: #f0f0f0;
  border-radius: 10px; padding: 1px 7px; min-width: 18px; text-align: center;
}
.dept-users { padding-left: 6px; }
</style>
