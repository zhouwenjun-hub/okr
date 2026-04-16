<template>
  <div class="system-view">
    <div class="system-sidebar">
      <div class="sidebar-title">系统管理</div>
      <div class="sidebar-menu">
        <div class="menu-item" :class="{ active: activeTab === 'department' }" @click="activeTab = 'department'">
          <span class="menu-icon">🏢</span>部门管理
        </div>
        <div class="menu-item" :class="{ active: activeTab === 'period' }" @click="activeTab = 'period'">
          <span class="menu-icon">📅</span>周期管理
        </div>
      </div>
    </div>
    <div class="system-content">
      <department-manage v-if="activeTab === 'department'" />
      <period-manage v-else-if="activeTab === 'period'" />
    </div>
  </div>
</template>

<script>
import DepartmentManageView from '@/views/DepartmentManageView.vue'
import PeriodManageView from '@/views/PeriodManageView.vue'

export default {
  name: 'SystemManageView',
  components: {
    DepartmentManage: DepartmentManageView,
    PeriodManage: PeriodManageView
  },
  data() {
    return {
      activeTab: 'department'
    }
  }
}
</script>

<style scoped>
.system-view {
  display: flex; gap: 0; min-height: calc(100vh - 60px);
  margin-top: 60px;
}
.system-sidebar {
  width: 200px; background: #fff; border-right: 1px solid #e5e7eb;
  padding: 24px 0; flex-shrink: 0;
}
.sidebar-title {
  font-size: 16px; font-weight: 600; color: #333; padding: 0 24px 16px;
  border-bottom: 1px solid #e5e7eb; margin-bottom: 8px;
}
.sidebar-menu { padding: 8px 12px; }
.menu-item {
  display: flex; align-items: center; gap: 8px;
  padding: 10px 12px; border-radius: 8px; cursor: pointer;
  font-size: 14px; color: #555; transition: all 0.2s;
}
.menu-item:hover { background: #f5f7fa; color: #3370ff; }
.menu-item.active { background: #e8f1ff; color: #3370ff; font-weight: 600; }
.menu-icon { width: 20px; text-align: center; font-size: 15px; }
.system-content {
  flex: 1; padding: 24px; overflow-y: auto; background: #f7f8fa;
}
</style>
