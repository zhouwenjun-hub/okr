<template>
  <div class="dashboard-view">
    <!-- 顶部筛选栏 -->
    <div class="dashboard-filters">
      <div class="filter-group">
        <label>周期</label>
        <select v-model="localFilters.periodId" @change="onFilterChange">
          <option v-for="p in periods" :key="p.id" :value="p.id">{{ p.name }}</option>
        </select>
      </div>
      <div class="filter-group">
        <label>范围</label>
        <select v-model="localFilters.deptId" @change="onFilterChange">
          <option :value="null">全公司</option>
          <option v-for="d in departments" :key="d.id" :value="d.id">{{ d.name }}</option>
        </select>
      </div>
      <div class="filter-group">
        <label>人员类型</label>
        <div class="personnel-type-group">
          <button
            v-for="pt in personnelTypes"
            :key="pt.value"
            :class="['pt-btn', { active: localFilters.personnelType === pt.value }]"
            @click="localFilters.personnelType = pt.value; onFilterChange()"
          >{{ pt.label }}</button>
        </div>
      </div>
    </div>

    <!-- 四个指标卡片 -->
    <div class="metric-cards">
      <metric-card
        title="填写率"
        :value="overview && overview.fillRate.value"
        :company-avg="overview && overview.fillRate.companyAvg"
        color="#3370ff"
        icon="edit"
      />
      <metric-card
        title="对齐率"
        :value="overview && overview.alignmentRate.value"
        :company-avg="overview && overview.alignmentRate.companyAvg"
        color="#52c41a"
        icon="link"
      />
      <metric-card
        title="近7天进度更新率"
        :value="overview && overview.updateRate.value"
        :company-avg="overview && overview.updateRate.companyAvg"
        color="#fa8c16"
        icon="refresh"
      />
      <metric-card
        title="打分率"
        :value="overview && overview.scoringRate.value"
        :company-avg="overview && overview.scoringRate.companyAvg"
        color="#722ed1"
        icon="star"
      />
    </div>

    <!-- 关注事项 -->
    <div class="dashboard-section" v-if="activeAttentionItems.length">
      <div class="section-header">
        <h3>关注事项</h3>
      </div>
      <div class="attention-list">
        <attention-item
          v-for="item in activeAttentionItems"
          :key="item.id"
          :item="item"
          @dismiss="dismissItem(item.id)"
        />
      </div>
    </div>

    <!-- Objective 数据分布 -->
    <div class="dashboard-section">
      <div class="section-header">
        <h3>Objective 数据分布</h3>
      </div>
      <distribution-charts />
    </div>

    <!-- 数据详情 -->
    <div class="dashboard-section">
      <div class="section-header">
        <h3>数据详情</h3>
      </div>
      <details-table />
    </div>
  </div>
</template>

<script>
import { mapGetters, mapActions } from 'vuex'
import MetricCard from '@/components/dashboard/MetricCard.vue'
import AttentionItem from '@/components/dashboard/AttentionItem.vue'
import DistributionCharts from '@/components/dashboard/DistributionCharts.vue'
import DetailsTable from '@/components/dashboard/DetailsTable.vue'

export default {
  name: 'DashboardView',
  components: { MetricCard, AttentionItem, DistributionCharts, DetailsTable },
  data() {
    return {
      localFilters: {
        periodId: null,
        deptId: null,
        personnelType: 'all'
      },
      personnelTypes: [
        { label: '全部', value: 'all' },
        { label: '管理者', value: 'leader' },
        { label: '普通员工', value: 'employee' }
      ]
    }
  },
  computed: {
    ...mapGetters('okr', ['periods', 'currentPeriodId']),
    ...mapGetters('department', ['departments']),
    ...mapGetters('dashboard', ['overview', 'activeAttentionItems', 'distribution', 'details'])
  },
  mounted() {
    this.initFilters()
  },
  methods: {
    ...mapActions('dashboard', ['updateFilters', 'dismissAttentionItem', 'loadAllDashboard']),
    initFilters() {
      this.localFilters.periodId = this.currentPeriodId
      this.updateFilters({
        periodId: this.localFilters.periodId,
        deptId: this.localFilters.deptId,
        personnelType: this.localFilters.personnelType
      })
    },
    onFilterChange() {
      this.updateFilters({
        periodId: this.localFilters.periodId,
        deptId: this.localFilters.deptId,
        personnelType: this.localFilters.personnelType
      })
    },
    dismissItem(itemId) {
      this.dismissAttentionItem(itemId)
    }
  }
}
</script>

<style scoped>
.dashboard-view {
  max-width: 1200px;
  margin: 0 auto;
}
.dashboard-filters {
  display: flex;
  align-items: flex-end;
  gap: 24px;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 16px 20px;
  margin-bottom: 24px;
}
.filter-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.filter-group label {
  font-size: 13px;
  color: #666;
}
.filter-group select {
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  padding: 8px 12px;
  font-size: 14px;
  color: #333;
  background: #fff;
  outline: none;
  min-width: 160px;
}
.filter-group select:focus {
  border-color: #3370ff;
  box-shadow: 0 0 0 2px rgba(51, 112, 255, 0.1);
}
.personnel-type-group {
  display: flex;
  gap: 0;
}
.pt-btn {
  background: #fff;
  border: 1px solid #e5e7eb;
  padding: 7px 16px;
  font-size: 13px;
  color: #666;
  cursor: pointer;
}
.pt-btn:first-child {
  border-radius: 6px 0 0 6px;
}
.pt-btn:last-child {
  border-radius: 0 6px 6px 0;
}
.pt-btn:not(:first-child) {
  margin-left: -1px;
}
.pt-btn.active {
  background: #3370ff;
  color: #fff;
  border-color: #3370ff;
  z-index: 1;
  position: relative;
}
.metric-cards {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
}
.dashboard-section {
  margin-bottom: 24px;
}
.section-header {
  margin-bottom: 12px;
}
.section-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}
.attention-list {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 4px 20px;
}
</style>