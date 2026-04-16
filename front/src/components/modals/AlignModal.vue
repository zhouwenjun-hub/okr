<template>
  <div class="modal-overlay" v-if="visible" @click.self="close">
    <div class="modal-content modal-lg">
      <div class="modal-header">
        <div class="modal-title">
          <button v-if="step === 2" class="back-btn" @click="step = 1">&larr; 返回</button>
          添加对齐
        </div>
        <button class="modal-close" @click="close">&times;</button>
      </div>
      <div class="modal-body">
        <!-- Step 1: 选择员工 -->
        <div v-if="step === 1">
          <div class="search-box">
            <input class="form-input" v-model="searchText" placeholder="搜索员工姓名...">
          </div>
          <div class="employee-list">
            <div v-for="emp in filteredEmployees" :key="emp.id" class="employee-item" @click="selectEmployee(emp)">
              <div class="employee-avatar" :style="{ background: emp.color }">{{ emp.avatar }}</div>
              <div class="employee-info">
                <div class="employee-name">{{ emp.displayName }}</div>
                <div class="employee-role">{{ emp.role }}</div>
              </div>
            </div>
            <div v-if="filteredEmployees.length === 0" class="empty-hint">未找到匹配的员工</div>
          </div>
        </div>
        <!-- Step 2: 选择目标 -->
        <div v-if="step === 2">
          <div class="selected-employee">
            <div class="employee-avatar" :style="{ background: selectedEmployee.color }">{{ selectedEmployee.avatar }}</div>
            <span class="employee-name">{{ selectedEmployee.displayName }}</span>
          </div>
          <div class="objective-list">
            <div v-for="obj in employeeObjectives" :key="obj.id" class="objective-item" @click="selectObjective(obj)">
              <div class="objective-title">{{ obj.title }}</div>
              <div class="objective-progress">
                <div class="progress-bar">
                  <div class="progress-fill" :style="{ width: obj.progress + '%', background: progressColor(obj.progress) }"></div>
                </div>
                <span class="progress-text">{{ obj.progress }}%</span>
              </div>
            </div>
            <div v-if="employeeObjectives.length === 0" class="empty-hint">该员工暂无目标</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'AlignModal',
  data() {
    return {
      visible: false,
      step: 1,
      okrId: null,
      searchText: '',
      selectedEmployee: null,
      employeeObjectives: []
    }
  },
  computed: {
    filteredEmployees() {
      const q = this.searchText.trim().toLowerCase()
      const allUsers = this.$store.getters['user/allUsers']
      return allUsers.filter(e => !q || e.displayName.toLowerCase().includes(q))
    }
  },
  mounted() {
    this.$root.$on('open-align-modal', this.open)
  },
  beforeDestroy() {
    this.$root.$off('open-align-modal', this.open)
  },
  methods: {
    open(okrId) {
      this.okrId = okrId
      this.step = 1
      this.searchText = ''
      this.selectedEmployee = null
      this.employeeObjectives = []
      this.visible = true
    },
    close() { this.visible = false },
    async selectEmployee(emp) {
      this.selectedEmployee = emp
      this.employeeObjectives = []
      const periodId = this.$store.getters['okr/currentPeriodId']
      if (periodId && emp.id) {
        await this.$store.dispatch('okr/loadUserOkr', { userId: emp.id, periodId })
        const objectives = this.$store.getters['okr/currentObjectives']
        this.employeeObjectives = objectives || []
      }
      this.step = 2
    },
    selectObjective(obj) {
      this.$store.dispatch('alignment/addAlignment', {
        okrId: this.okrId,
        superiorName: this.selectedEmployee.displayName,
        objectiveTitle: obj.title
      })
      this.$root.$emit('show-toast', `已添加对齐到 ${this.selectedEmployee.displayName} 的目标`)
      this.close()
    },
    progressColor(p) {
      if (p >= 100) return '#52c41a'
      if (p >= 60) return '#3370ff'
      if (p >= 30) return '#fa8c16'
      return '#f5222d'
    }
  }
}
</script>

<style scoped>
.modal-overlay {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.4); display: flex; align-items: center;
  justify-content: center; z-index: 1000;
}
.modal-content {
  background: #fff; border-radius: 12px; max-width: 90vw;
  box-shadow: 0 8px 24px rgba(0,0,0,0.15); animation: modalSlideIn 0.3s ease;
}
.modal-lg { width: 560px; }
.modal-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 20px 24px; border-bottom: 1px solid #f0f0f0;
}
.modal-title { font-size: 16px; font-weight: 600; color: #1f2329; display: flex; align-items: center; gap: 8px; }
.back-btn {
  background: none; border: none; color: #3370ff; cursor: pointer;
  font-size: 16px; padding: 0; line-height: 1;
}
.back-btn:hover { text-decoration: underline; }
.modal-close {
  background: none; border: none; font-size: 20px; color: #999;
  cursor: pointer; padding: 0 4px; line-height: 1;
}
.modal-close:hover { color: #333; }
.modal-body { padding: 16px 24px; max-height: 400px; overflow-y: auto; }
.search-box { margin-bottom: 12px; }
.form-input {
  width: 100%; padding: 8px 12px; border: 1px solid #d9d9d9;
  border-radius: 6px; font-size: 14px; outline: none; transition: all 0.3s;
  box-sizing: border-box;
}
.form-input:focus { border-color: #3370ff; box-shadow: 0 0 0 2px rgba(51,112,255,0.1); }
.employee-list { display: flex; flex-direction: column; gap: 4px; }
.employee-item {
  display: flex; align-items: center; gap: 12px; padding: 10px 12px;
  border-radius: 8px; cursor: pointer; transition: background 0.2s;
}
.employee-item:hover { background: #f5f7fa; }
.employee-avatar {
  width: 36px; height: 36px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 14px; font-weight: 500; flex-shrink: 0;
}
.employee-info { display: flex; flex-direction: column; }
.employee-name { font-size: 14px; font-weight: 500; color: #333; }
.employee-role { font-size: 12px; color: #999; }
.selected-employee {
  display: flex; align-items: center; gap: 10px;
  padding: 8px 0 12px; border-bottom: 1px solid #f0f0f0; margin-bottom: 12px;
}
.objective-list { display: flex; flex-direction: column; gap: 8px; }
.objective-item {
  padding: 12px; background: #fafbfc; border-radius: 8px;
  cursor: pointer; transition: all 0.2s;
}
.objective-item:hover { background: #e8f1ff; }
.objective-title { font-size: 14px; color: #333; margin-bottom: 8px; line-height: 1.5; }
.objective-progress { display: flex; align-items: center; gap: 8px; }
.progress-bar {
  flex: 1; height: 6px; background: #e5e7eb; border-radius: 3px; overflow: hidden;
}
.progress-fill { height: 100%; border-radius: 3px; transition: width 0.3s; }
.progress-text { font-size: 12px; color: #666; white-space: nowrap; }
.empty-hint { text-align: center; color: #999; padding: 24px 0; font-size: 14px; }
</style>
