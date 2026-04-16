<template>
  <div class="details-table-container">
    <div class="details-toolbar">
      <div class="details-tabs">
        <button
          v-for="t in tabs"
          :key="t.value"
          :class="['tab-btn', { active: activeTab === t.value }]"
          @click="switchTab(t.value)"
        >{{ t.label }}</button>
      </div>
      <div class="details-search">
        <input
          v-model="keyword"
          placeholder="搜索..."
          @keyup.enter="onSearch"
        />
        <button class="search-btn" @click="onSearch">搜索</button>
      </div>
    </div>
    <table class="details-table">
      <thead>
        <tr>
          <th>名称</th>
          <th>人员类型</th>
          <th>填写量</th>
          <th>对齐量</th>
          <th>距上次更新(天)</th>
          <th>打分量</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in list" :key="row.id">
          <td>{{ row.name }}</td>
          <td>{{ row.personnelType }}</td>
          <td>{{ row.fillCount }}/{{ row.fillTotal }}</td>
          <td>{{ row.alignCount }}/{{ row.alignTotal }}</td>
          <td>{{ row.avgUpdateDaysAgo }}</td>
          <td>{{ row.scoreCount }}/{{ row.scoreTotal }}</td>
        </tr>
        <tr v-if="list.length === 0">
          <td colspan="6" class="empty-row">暂无数据</td>
        </tr>
      </tbody>
    </table>
    <div class="details-pagination" v-if="total > 0">
      <span class="page-info">{{ pageNum }} / {{ totalPages }} 页，共 {{ total }} 条</span>
      <button class="btn-page" :disabled="pageNum <= 1" @click="goPage(pageNum - 1)">上一页</button>
      <button class="btn-page" :disabled="pageNum >= totalPages" @click="goPage(pageNum + 1)">下一页</button>
    </div>
  </div>
</template>

<script>
import { mapGetters, mapActions } from 'vuex'

export default {
  name: 'DetailsTable',
  data() {
    return {
      keyword: '',
      activeTab: 'department',
      tabs: [
        { label: '部门', value: 'department' },
        { label: '人员', value: 'person' }
      ]
    }
  },
  computed: {
    ...mapGetters('dashboard', ['details', 'filters']),
    list() { return this.details.list || [] },
    total() { return this.details.total || 0 },
    pageNum() { return this.details.pageNum || 1 },
    pageSize() { return this.details.pageSize || 20 },
    totalPages() { return Math.max(1, Math.ceil(this.total / this.pageSize)) }
  },
  methods: {
    ...mapActions('dashboard', ['updateFilters', 'loadDetails']),
    switchTab(tab) {
      this.activeTab = tab
      this.updateFilters({ tab, pageNum: 1 })
    },
    onSearch() {
      this.updateFilters({ keyword: this.keyword, pageNum: 1 })
    },
    goPage(page) {
      this.updateFilters({ pageNum: page })
    }
  }
}
</script>

<style scoped>
.details-table-container {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 16px;
}
.details-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.details-tabs {
  display: flex;
  border-bottom: 1px solid #e5e7eb;
}
.tab-btn {
  background: none;
  border: none;
  padding: 8px 20px;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  margin-bottom: -1px;
}
.tab-btn.active {
  color: #3370ff;
  font-weight: 600;
  border-bottom-color: #3370ff;
}
.tab-btn:hover {
  color: #3370ff;
}
.details-search {
  display: flex;
  gap: 8px;
}
.details-search input {
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  padding: 6px 12px;
  font-size: 13px;
  width: 180px;
  outline: none;
}
.details-search input:focus {
  border-color: #3370ff;
  box-shadow: 0 0 0 2px rgba(51, 112, 255, 0.1);
}
.search-btn {
  background: #3370ff;
  color: #fff;
  border: none;
  border-radius: 6px;
  padding: 6px 16px;
  font-size: 13px;
  cursor: pointer;
}
.search-btn:hover {
  background: #2860e0;
}
.details-table {
  width: 100%;
  border-collapse: collapse;
}
.details-table th,
.details-table td {
  padding: 10px 12px;
  text-align: left;
  font-size: 13px;
  border-bottom: 1px solid #f0f0f0;
}
.details-table th {
  color: #999;
  font-weight: 500;
  background: #fafafa;
}
.details-table td {
  color: #333;
}
.empty-row {
  text-align: center;
  color: #999;
  padding: 40px 0 !important;
}
.details-pagination {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 16px;
  padding-top: 12px;
}
.page-info {
  font-size: 13px;
  color: #999;
}
.btn-page {
  background: #fff;
  border: 1px solid #d9d9d9;
  border-radius: 6px;
  padding: 4px 12px;
  font-size: 13px;
  color: #333;
  cursor: pointer;
}
.btn-page:hover:not(:disabled) {
  color: #3370ff;
  border-color: #3370ff;
}
.btn-page:disabled {
  color: #d9d9d9;
  cursor: not-allowed;
}
</style>
