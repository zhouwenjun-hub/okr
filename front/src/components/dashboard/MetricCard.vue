<template>
  <div class="metric-card" :style="{ borderTop: `3px solid ${color}` }">
    <div class="metric-icon" :style="{ backgroundColor: color + '15', color: color }">
      <span v-if="icon === 'edit'">&#9998;</span>
      <span v-else-if="icon === 'link'">&#128279;</span>
      <span v-else-if="icon === 'refresh'">&#8635;</span>
      <span v-else-if="icon === 'star'">&#9733;</span>
    </div>
    <div class="metric-info">
      <div class="metric-title">{{ title }}</div>
      <div class="metric-value" :style="{ color: color }">
        {{ value != null ? value.toFixed(1) + '%' : '--' }}
      </div>
      <div class="metric-avg">
        公司均值 {{ companyAvg != null ? companyAvg.toFixed(1) + '%' : '--' }}
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'MetricCard',
  props: {
    title: { type: String, required: true },
    value: { type: Number, default: null },
    companyAvg: { type: Number, default: null },
    color: { type: String, default: '#3370ff' },
    icon: { type: String, default: 'edit' }
  }
}
</script>

<style scoped>
.metric-card {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 20px;
  flex: 1;
  min-width: 220px;
  display: flex;
  align-items: center;
  gap: 16px;
}
.metric-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}
.metric-info {
  flex: 1;
}
.metric-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 4px;
}
.metric-value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1.2;
}
.metric-avg {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}
</style>
