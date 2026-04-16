<template>
  <div class="period-manage-view">
    <div class="page-header">
      <h2>周期管理</h2>
      <button class="btn-primary" @click="showAddModal = true">+ 新建周期</button>
    </div>
    <div class="period-list">
      <div v-for="p in periodList" :key="p.id" class="period-card" :class="{ archived: p.status === 0 }">
        <div class="period-info">
          <div class="period-name">{{ p.name }}</div>
          <div class="period-date">{{ p.startDate }} ~ {{ p.endDate }}</div>
          <div class="period-status">
            <span v-if="p.status === 1" class="status-active">进行中</span>
            <span v-else class="status-archived">已归档</span>
          </div>
        </div>
        <div class="period-actions">
          <button class="btn-text" @click="editPeriod(p)">编辑</button>
          <button v-if="p.status === 1" class="btn-text btn-warn" @click="archivePeriod(p)">归档</button>
        </div>
      </div>
      <div v-if="!periodList.length" class="empty-tip">暂无周期数据</div>
    </div>

    <!-- 新建/编辑弹窗 -->
    <div v-if="showAddModal" class="modal-overlay" @click.self="showAddModal = false">
      <div class="modal-box">
        <h3>{{ editingPeriod ? '编辑周期' : '新建周期' }}</h3>
        <div class="form-row">
          <label>周期名称</label>
          <input v-model="form.name" class="form-input" placeholder="如 2025 Q1" />
        </div>
        <div class="form-row">
          <label>开始日期</label>
          <input v-model="form.startDate" type="date" class="form-input" />
        </div>
        <div class="form-row">
          <label>结束日期</label>
          <input v-model="form.endDate" type="date" class="form-input" />
        </div>
        <div class="modal-actions">
          <button class="btn-cancel" @click="showAddModal = false">取消</button>
          <button class="btn-primary" @click="handleSubmit">确认</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getPeriods, createPeriod, updatePeriod, archivePeriod as archivePeriodApi } from '@/api/period'

export default {
  name: 'PeriodManageView',
  data() {
    return {
      periodList: [],
      showAddModal: false,
      editingPeriod: null,
      form: { name: '', startDate: '', endDate: '' }
    }
  },
  async mounted() {
    await this.loadPeriods()
  },
  methods: {
    async loadPeriods() {
      const res = await getPeriods()
      this.periodList = res.data || []
    },
    editPeriod(p) {
      this.editingPeriod = p
      this.form = { name: p.name, startDate: p.startDate, endDate: p.endDate }
      this.showAddModal = true
    },
    async handleSubmit() {
      if (!this.form.name || !this.form.startDate || !this.form.endDate) return alert('请填写完整')
      try {
        if (this.editingPeriod) {
          await updatePeriod(this.editingPeriod.id, this.form)
        } else {
          await createPeriod(this.form)
        }
        this.showAddModal = false
        this.editingPeriod = null
        this.form = { name: '', startDate: '', endDate: '' }
        this.loadPeriods()
      } catch (e) {
        alert(e.message || '操作失败')
      }
    },
    async archivePeriod(p) {
      if (!confirm(`确认归档 ${p.name}？`)) return
      try {
        await archivePeriodApi(p.id)
        this.loadPeriods()
      } catch (e) {
        alert(e.message || '归档失败')
      }
    }
  }
}
</script>

<style scoped>
.period-manage-view { max-width: 800px; }
.page-header {
  display: flex; align-items: center; justify-content: space-between;
  margin-bottom: 24px;
}
.page-header h2 { font-size: 20px; font-weight: 600; margin: 0; }
.period-card {
  display: flex; align-items: center; justify-content: space-between;
  background: #fff; border: 1px solid #e5e7eb; border-radius: 8px;
  padding: 16px 20px; margin-bottom: 12px;
}
.period-card.archived { opacity: 0.6; }
.period-name { font-size: 16px; font-weight: 500; }
.period-date { font-size: 13px; color: #999; margin-top: 4px; }
.status-active { font-size: 12px; color: #52c41a; background: #f6ffed; padding: 2px 8px; border-radius: 4px; }
.status-archived { font-size: 12px; color: #999; background: #f5f5f5; padding: 2px 8px; border-radius: 4px; }
.period-actions { display: flex; gap: 8px; }
.btn-text {
  background: none; border: none; font-size: 13px; cursor: pointer;
  color: #3370ff; padding: 4px 8px;
}
.btn-text:hover { text-decoration: underline; }
.btn-warn { color: #fa8c16; }
.empty-tip { color: #999; text-align: center; padding: 40px; }

.btn-primary {
  background: #3370ff; color: #fff; border: none; border-radius: 6px;
  padding: 8px 16px; font-size: 14px; cursor: pointer;
}
.btn-primary:hover { background: #2860e0; }
.btn-cancel {
  background: #fff; color: #333; border: 1px solid #d9d9d9; border-radius: 6px;
  padding: 8px 16px; font-size: 14px; cursor: pointer;
}

.modal-overlay {
  position: fixed; top: 0; left: 0; width: 100vw; height: 100vh;
  background: rgba(0,0,0,0.4); display: flex; align-items: center; justify-content: center; z-index: 1000;
}
.modal-box {
  background: #fff; border-radius: 12px; padding: 24px; width: 420px; max-width: 90vw;
}
.modal-box h3 { font-size: 18px; margin: 0 0 20px; }
.form-row { margin-bottom: 14px; }
.form-row label { display: block; font-size: 13px; color: #666; margin-bottom: 6px; font-weight: 500; }
.form-input {
  width: 100%; padding: 8px 12px; border: 1px solid #e5e7eb; border-radius: 6px;
  font-size: 14px; outline: none; box-sizing: border-box;
}
.form-input:focus { border-color: #3370ff; box-shadow: 0 0 0 2px rgba(51,112,255,0.1); }
.modal-actions { display: flex; gap: 12px; justify-content: flex-end; margin-top: 20px; }
</style>
