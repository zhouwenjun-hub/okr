<template>
  <div class="alignment-node" :class="{ 'level-0': level === 0 }">
    <div class="node-card" @click="toggleExpand">
      <div class="node-connector" v-if="level > 0"></div>
      <div class="node-content">
        <div class="node-header">
          <div class="node-avatar" :style="{ background: node.user.color }">{{ node.user.avatar }}</div>
          <div class="node-info">
            <div class="node-name">{{ node.user.name }}</div>
            <div class="node-role" v-if="node.user.role">{{ node.user.role }}</div>
          </div>
          <div class="node-status" :class="statusClass">{{ statusText }}</div>
        </div>
        <div class="node-objective">{{ node.objective.title }}</div>
        <div class="node-progress">
          <div class="progress-bar">
            <div class="progress-fill" :style="{ width: (node.objective.progress || 0) + '%', background: progressColor(node.objective.progress || 0) }"></div>
          </div>
          <span class="progress-text" :style="{ color: progressColor(node.objective.progress || 0) }">{{ node.objective.progress || 0 }}%</span>
        </div>
        <div v-if="node.children && node.children.length" class="expand-hint">
          {{ expanded ? '收起' : `展开 (${node.children.length})` }}
        </div>
      </div>
    </div>
    <div v-if="expanded && node.children && node.children.length" class="node-children">
      <alignment-node v-for="(child, idx) in node.children" :key="idx" :node="child" :level="level + 1" />
    </div>
  </div>
</template>

<script>
export default {
  name: 'AlignmentNode',
  props: {
    node: { type: Object, required: true },
    level: { type: Number, default: 0 }
  },
  data() {
    return { expanded: this.level === 0 }
  },
  computed: {
    statusClass() {
      const p = this.node.objective.progress || 0
      if (p >= 100) return 'status-done'
      if (p >= 60) return 'status-normal'
      if (p >= 30) return 'status-risk'
      return 'status-delayed'
    },
    statusText() {
      const p = this.node.objective.progress || 0
      if (p >= 100) return '已完成'
      if (p >= 60) return '正常'
      if (p >= 30) return '有风险'
      return '已延期'
    }
  },
  methods: {
    toggleExpand() {
      if (this.node.children && this.node.children.length) {
        this.expanded = !this.expanded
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
.alignment-node { margin-left: 0; }
.level-0 { margin-left: 0; }
.node-children { margin-left: 32px; padding-left: 16px; border-left: 2px solid #e5e7eb; }
.node-card {
  background: #fff; border-radius: 8px; padding: 12px 16px;
  margin-bottom: 8px; box-shadow: 0 1px 3px rgba(0,0,0,0.05);
  cursor: pointer; transition: all 0.2s; position: relative;
}
.node-card:hover { box-shadow: 0 2px 8px rgba(0,0,0,0.1); }
.node-content { position: relative; }
.node-header { display: flex; align-items: center; gap: 10px; margin-bottom: 8px; }
.node-avatar {
  width: 32px; height: 32px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 14px; font-weight: 500; flex-shrink: 0;
}
.node-info { flex: 1; }
.node-name { font-size: 14px; font-weight: 600; color: #333; }
.node-role { font-size: 12px; color: #999; }
.node-status {
  font-size: 12px; padding: 2px 8px; border-radius: 10px;
  flex-shrink: 0;
}
.status-done { background: #f6ffed; color: #52c41a; }
.status-normal { background: #e8f1ff; color: #3370ff; }
.status-risk { background: #fff7e6; color: #fa8c16; }
.status-delayed { background: #fff1f0; color: #f5222d; }
.node-objective { font-size: 14px; color: #333; line-height: 1.5; margin-bottom: 8px; }
.node-progress { display: flex; align-items: center; gap: 8px; }
.progress-bar { flex: 1; height: 6px; background: #e5e7eb; border-radius: 3px; overflow: hidden; }
.progress-fill { height: 100%; border-radius: 3px; transition: width 0.3s; }
.progress-text { font-size: 13px; font-weight: 600; white-space: nowrap; }
.expand-hint { font-size: 12px; color: #3370ff; margin-top: 6px; }
</style>
