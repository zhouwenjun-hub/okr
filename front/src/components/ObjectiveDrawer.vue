<template>
  <transition name="drawer">
    <div class="drawer-overlay" v-if="visible" @click.self="close">
      <div class="drawer-panel">
        <div class="drawer-header">
          <div class="drawer-title">目标详情</div>
          <button class="drawer-close" @click="close">&times;</button>
        </div>
        <div class="drawer-body" v-if="objective">
          <!-- 目标基本信息 -->
          <div class="drawer-section">
            <div class="drawer-obj-header">
              <div class="drawer-obj-avatar" :style="{ background: userColor }">{{ userAvatar }}</div>
              <div class="drawer-obj-user">
                <div class="drawer-obj-name">{{ userName }}</div>
                <div class="drawer-obj-role" v-if="userRole">{{ userRole }}</div>
              </div>
              <div class="drawer-obj-status" :class="statusClass">{{ statusText }}</div>
            </div>
            <div class="drawer-obj-title">{{ objective.label }}</div>
            <div class="drawer-obj-progress">
              <div class="progress-bar">
                <div class="progress-fill" :style="{ width: (objective.progress || 0) + '%', background: progressColor(objective.progress || 0) }"></div>
              </div>
              <span class="progress-text" :style="{ color: progressColor(objective.progress || 0) }">{{ objective.progress || 0 }}%</span>
            </div>
          </div>

          <!-- Key Result 列表 -->
          <div class="drawer-section">
            <div class="drawer-section-title">Key Results</div>
            <div v-if="loading" class="drawer-loading">加载中...</div>
            <div v-else-if="keyResults.length === 0" class="drawer-empty">暂无 Key Result</div>
            <div v-else class="drawer-kr-list">
              <div v-for="(kr, index) in keyResults" :key="kr.id" class="drawer-kr-item">
                <div class="drawer-kr-number">{{ index + 1 }}</div>
                <div class="drawer-kr-content">
                  <div class="drawer-kr-title">{{ kr.title }}</div>
                  <div class="drawer-kr-meta">
                    <span>进度: <strong :style="{ color: progressColor(kr.progress || 0) }">{{ kr.progress || 0 }}%</strong></span>
                    <span>权重: {{ kr.weight || 0 }}%</span>
                    <span>得分: {{ kr.score || 0 }}</span>
                  </div>
                  <div class="drawer-kr-progress">
                    <div class="progress-bar small">
                      <div class="progress-fill" :style="{ width: (kr.progress || 0) + '%', background: progressColor(kr.progress || 0) }"></div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </transition>
</template>

<script>
import { getKeyResults } from '@/api/keyResult'

export default {
  name: 'ObjectiveDrawer',
  data() {
    return {
      visible: false,
      loading: false,
      objective: null,
      keyResults: [],
      userName: '',
      userAvatar: '',
      userColor: '',
      userRole: ''
    }
  },
  computed: {
    statusClass() {
      const p = this.objective ? (this.objective.progress || 0) : 0
      if (p >= 100) return 'status-done'
      if (p >= 60) return 'status-normal'
      if (p >= 30) return 'status-risk'
      return 'status-delayed'
    },
    statusText() {
      const p = this.objective ? (this.objective.progress || 0) : 0
      if (p >= 100) return '已完成'
      if (p >= 60) return '正常'
      if (p >= 30) return '有风险'
      return '已延期'
    }
  },
  mounted() {
    document.addEventListener('keydown', this.handleKeydown)
  },
  beforeDestroy() {
    document.removeEventListener('keydown', this.handleKeydown)
  },
  methods: {
    open(nodeData) {
      this.objective = nodeData
      this.userName = nodeData.userName || ''
      this.userAvatar = nodeData.userAvatar || ''
      this.userColor = nodeData.userColor || '#999'
      this.userRole = nodeData.userRole || ''
      this.visible = true
      this.loadKeyResults(nodeData.objectiveId)
    },
    close() {
      this.visible = false
      this.objective = null
      this.keyResults = []
    },
    async loadKeyResults(objectiveId) {
      if (!objectiveId) {
        this.keyResults = []
        return
      }
      this.loading = true
      try {
        const res = await getKeyResults(objectiveId)
        this.keyResults = res.data || []
      } catch (e) {
        this.keyResults = []
      } finally {
        this.loading = false
      }
    },
    handleKeydown(e) {
      if (e.key === 'Escape' && this.visible) {
        this.close()
      }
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
.drawer-overlay {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.2); z-index: 900;
}
.drawer-panel {
  position: fixed; top: 0; right: 0; bottom: 0;
  width: 480px; max-width: 90vw;
  background: #fff; box-shadow: -4px 0 24px rgba(0,0,0,0.1);
  display: flex; flex-direction: column; z-index: 901;
}
.drawer-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 20px 24px; border-bottom: 1px solid #f0f0f0; flex-shrink: 0;
}
.drawer-title { font-size: 16px; font-weight: 600; color: #1f2329; }
.drawer-close {
  background: none; border: none; font-size: 20px; color: #999;
  cursor: pointer; padding: 0 4px; line-height: 1;
}
.drawer-close:hover { color: #333; }
.drawer-body { flex: 1; overflow-y: auto; padding: 24px; }
.drawer-section { margin-bottom: 24px; }
.drawer-section-title {
  font-size: 14px; font-weight: 600; color: #333;
  margin-bottom: 12px; padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
}
.drawer-obj-header { display: flex; align-items: center; gap: 10px; margin-bottom: 12px; }
.drawer-obj-avatar {
  width: 36px; height: 36px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 15px; font-weight: 500; flex-shrink: 0;
}
.drawer-obj-user { flex: 1; }
.drawer-obj-name { font-size: 15px; font-weight: 600; color: #333; }
.drawer-obj-role { font-size: 12px; color: #999; }
.drawer-obj-status {
  font-size: 12px; padding: 2px 10px; border-radius: 10px; flex-shrink: 0;
}
.status-done { background: #f6ffed; color: #52c41a; }
.status-normal { background: #e8f1ff; color: #3370ff; }
.status-risk { background: #fff7e6; color: #fa8c16; }
.status-delayed { background: #fff1f0; color: #f5222d; }
.drawer-obj-title {
  font-size: 18px; font-weight: 600; color: #1f2329;
  line-height: 1.5; margin-bottom: 12px;
}
.drawer-obj-progress { display: flex; align-items: center; gap: 10px; }
.progress-bar {
  flex: 1; height: 8px; background: #e5e7eb; border-radius: 4px; overflow: hidden;
}
.progress-bar.small { height: 6px; }
.progress-fill { height: 100%; border-radius: 4px; transition: width 0.3s; }
.progress-text { font-size: 14px; font-weight: 700; white-space: nowrap; }
.drawer-kr-list { display: flex; flex-direction: column; gap: 8px; }
.drawer-kr-item {
  display: flex; align-items: flex-start; gap: 12px;
  padding: 12px; background: #fafbfc; border-radius: 8px;
}
.drawer-kr-number {
  width: 24px; height: 24px; background: #3370ff; color: #fff;
  border-radius: 50%; display: flex; align-items: center;
  justify-content: center; font-size: 12px; font-weight: 600;
  flex-shrink: 0; margin-top: 2px;
}
.drawer-kr-content { flex: 1; min-width: 0; }
.drawer-kr-title { font-size: 14px; color: #333; line-height: 1.5; margin-bottom: 4px; }
.drawer-kr-meta { display: flex; gap: 12px; font-size: 12px; color: #999; margin-bottom: 6px; }
.drawer-kr-meta strong { font-weight: 600; }
.drawer-loading, .drawer-empty { text-align: center; color: #999; padding: 20px 0; }

/* transition */
.drawer-enter-active, .drawer-leave-active { transition: opacity 0.3s; }
.drawer-enter, .drawer-leave-to { opacity: 0; }
.drawer-enter-active .drawer-panel,
.drawer-leave-active .drawer-panel { transition: transform 0.3s; }
.drawer-enter .drawer-panel { transform: translateX(100%); }
.drawer-enter-to .drawer-panel { transform: translateX(0); }
.drawer-leave .drawer-panel { transform: translateX(0); }
.drawer-leave-to .drawer-panel { transform: translateX(100%); }
</style>
