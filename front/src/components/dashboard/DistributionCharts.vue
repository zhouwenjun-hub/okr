<template>
  <div class="distribution-charts">
    <div class="chart-card">
      <div class="chart-title">Objective 数量</div>
      <v-chart class="chart" :option="countOption" :autoresize="true" />
    </div>
    <div class="chart-card">
      <div class="chart-title">Objective 状态</div>
      <v-chart class="chart" :option="statusOption" :autoresize="true" />
    </div>
    <div class="chart-card">
      <div class="chart-title">Objective 进度</div>
      <v-chart class="chart" :option="progressOption" :autoresize="true" />
    </div>
    <div class="chart-card">
      <div class="chart-title">Objective 打分</div>
      <v-chart class="chart" :option="scoreOption" :autoresize="true" />
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts/core'
import { BarChart, PieChart } from 'echarts/charts'
import {
  GridComponent,
  TooltipComponent,
  LegendComponent,
  TitleComponent
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import VChart from 'vue-echarts'
import { mapGetters } from 'vuex'

echarts.use([
  BarChart,
  PieChart,
  GridComponent,
  TooltipComponent,
  LegendComponent,
  TitleComponent,
  CanvasRenderer
])

const barBase = {
  tooltip: { trigger: 'axis' },
  grid: { top: 20, bottom: 30, left: 40, right: 10, containLabel: true },
  xAxis: { type: 'category' },
  yAxis: { type: 'value' }
}

export default {
  name: 'DistributionCharts',
  components: { VChart },
  computed: {
    ...mapGetters('dashboard', ['distribution']),
    countOption() {
      if (!this.distribution) return {}
      const d = this.distribution.objectiveCount
      return {
        ...barBase,
        xAxis: { ...barBase.xAxis, data: d.labels },
        series: [{
          type: 'bar',
          data: d.values,
          itemStyle: { color: '#3370ff', borderRadius: [4, 4, 0, 0] },
          barWidth: '40%'
        }]
      }
    },
    statusOption() {
      if (!this.distribution) return {}
      const d = this.distribution.objectiveStatus
      return {
        tooltip: { trigger: 'item' },
        legend: { bottom: 0, textStyle: { fontSize: 12 } },
        series: [{
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['50%', '45%'],
          data: d.labels.map((name, i) => ({
            name,
            value: d.values[i],
            itemStyle: { color: d.colors[i] }
          })),
          label: { show: false },
          emphasis: {
            itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.1)' }
          }
        }]
      }
    },
    progressOption() {
      if (!this.distribution) return {}
      const d = this.distribution.objectiveProgress
      const colors = ['#f5222d', '#fa8c16', '#3370ff', '#52c41a', '#52c41a']
      return {
        ...barBase,
        xAxis: { ...barBase.xAxis, data: d.labels },
        series: [{
          type: 'bar',
          data: d.values.map((v, i) => ({ value: v, itemStyle: { color: colors[i], borderRadius: [4, 4, 0, 0] } })),
          barWidth: '40%'
        }]
      }
    },
    scoreOption() {
      if (!this.distribution) return {}
      const d = this.distribution.objectiveScore
      return {
        ...barBase,
        xAxis: { ...barBase.xAxis, data: d.labels },
        series: [{
          type: 'bar',
          data: d.values,
          itemStyle: { color: '#722ed1', borderRadius: [4, 4, 0, 0] },
          barWidth: '40%'
        }]
      }
    }
  }
}
</script>

<style scoped>
.distribution-charts {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}
.chart-card {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 16px;
}
.chart-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 8px;
}
.chart {
  width: 100%;
  height: 260px;
}
</style>
