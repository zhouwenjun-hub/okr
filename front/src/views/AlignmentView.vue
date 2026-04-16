<template>
  <div class="alignment-view">
    <div v-if="loading" class="alignment-loading">
      <div class="loading-spinner"></div>
      <span>加载中...</span>
    </div>
    <div v-else-if="treeData.length === 0" style="text-align:center; padding:60px 0; color:#8f959e;">暂无 OKR 数据</div>
    <div v-else class="alignment-canvas" ref="canvas"
      @mousedown="onDragStart"
      @mousemove="onDragMove"
      @mouseup="onDragEnd"
      @mouseleave="onDragEnd"
      @wheel="onWheel"
    >
      <div class="alignment-canvas-inner" ref="canvasInner"
        :style="{ transform: 'translate(' + offsetX + 'px,' + offsetY + 'px) scale(' + scale + ')', visibility: ready ? 'visible' : 'hidden' }"
      >
        <vue-okr-tree
          :data="treeData"
          :left-data="leftTreeData"
          direction="horizontal"
          :only-both-tree="hasLeftData"
          :show-collapsable="true"
          :show-node-num="true"
          :default-expand-all="false"
          :default-expanded-keys="defaultExpandedKeys"
          label-width="auto"
          node-key="id"
          :render-content="renderContent"
          @node-click="onNodeClick"
        />
      </div>
    </div>
    <objective-drawer ref="drawer" />
  </div>
</template>

<script>
import { VueOkrTree } from 'vue-okr-tree/lib/vue-okr-tree.common'
import 'vue-okr-tree/lib/vue-okr-tree.css'
import { mapGetters } from 'vuex'
import ObjectiveDrawer from '@/components/ObjectiveDrawer.vue'

export default {
  name: 'AlignmentView',
  components: { VueOkrTree, ObjectiveDrawer },
  data() {
    return {
      loading: true,
      offsetX: 0,
      offsetY: 0,
      scale: 0.8,
      dragging: false,
      hasDragged: false,
      dragStartX: 0,
      dragStartY: 0,
      ready: false,
      startX: 0,
      startY: 0,
      startOffsetX: 0,
      startOffsetY: 0
    }
  },
  mounted() {
    this.loadTreeData()
  },
  watch: {
    treeData() {
      this.$nextTick(() => {
        // 等 vue-okr-tree 内部渲染完成后再居中
        setTimeout(() => this.centerContent(), 300)
      })
    },
    effectiveUserId() {
      this.loadTreeData()
    },
    currentPeriodId() {
      this.loadTreeData()
    }
  },
  computed: {
    ...mapGetters('alignment', ['alignmentTree']),
    ...mapGetters('okr', ['currentPeriodId']),
    ...mapGetters('user', ['effectiveUserId']),
    treeData() {
      const tree = this.alignmentTree
      if (!tree || !tree.objectives || tree.objectives.length === 0) return []
      // vue-okr-tree data 需要 label + children 结构
      return tree.objectives.map((obj, idx) => ({
        id: 'obj-' + idx,
        objectiveId: obj.id,
        label: obj.title,
        content: this.buildContent(obj),
        userName: tree.user.displayName || '',
        userAvatar: (tree.user.displayName || '').charAt(0),
        userColor: tree.user.color || '#3370ff',
        userRole: tree.user.role || '',
        progress: obj.progress || 0,
        children: this.buildChildren(obj.children || [])
      }))
    },
    defaultExpandedKeys() {
      return this.treeData.map(node => node.id)
    },
    hasLeftData() {
      const tree = this.alignmentTree
      return tree && tree.leftData && tree.leftData.length > 0
    },
    leftTreeData() {
      const tree = this.alignmentTree
      if (!tree || !tree.leftData || tree.leftData.length === 0) return []
      return tree.leftData.map((item, idx) => ({
        id: 'left-' + idx,
        objectiveId: item.objectiveId,
        label: item.objectiveTitle || '',
        content: item.objectiveProgress != null ? this.buildContent({ progress: item.objectiveProgress }) : '',
        userName: item.user ? (item.user.displayName || '') : '',
        userAvatar: item.user ? (item.user.displayName || '').charAt(0) : '',
        userColor: item.user ? (item.user.color || '#999') : '#999',
        userRole: item.user ? (item.user.role || '') : '',
        progress: item.objectiveProgress || 0,
        children: []
      }))
    }
  },
  methods: {
    loadTreeData() {
      const userId = this.effectiveUserId
      const periodId = this.currentPeriodId
      if (userId && periodId) {
        this.loading = true
        this.$store.dispatch('alignment/loadAlignmentTree', { userId, periodId })
          .finally(() => { this.loading = false })
      }
    },
    onDragStart(e) {
      if (e.button !== 0) return
      this.dragging = true
      this.hasDragged = false
      this.dragStartX = e.clientX
      this.dragStartY = e.clientY
      this.startX = e.clientX
      this.startY = e.clientY
      this.startOffsetX = this.offsetX
      this.startOffsetY = this.offsetY
    },
    onDragMove(e) {
      if (!this.dragging) return
      const dx = Math.abs(e.clientX - this.dragStartX)
      const dy = Math.abs(e.clientY - this.dragStartY)
      if (dx > 5 || dy > 5) {
        this.hasDragged = true
      }
      this.offsetX = this.startOffsetX + (e.clientX - this.startX)
      this.offsetY = this.startOffsetY + (e.clientY - this.startY)
    },
    onDragEnd() {
      this.dragging = false
    },
    onNodeClick(nodeData) {
      if (this.hasDragged) return
      this.$refs.drawer.open(nodeData)
    },
    onWheel(e) {
      e.preventDefault()
      const delta = e.deltaY > 0 ? -0.05 : 0.05
      this.scale = Math.min(2, Math.max(0.3, this.scale + delta))
    },
    centerContent() {
      const canvas = this.$refs.canvas
      const inner = this.$refs.canvasInner
      if (!canvas || !inner) {
        this.ready = true
        return
      }
      const cw = canvas.clientWidth
      const ch = canvas.clientHeight
      const iw = inner.scrollWidth * this.scale
      const ih = inner.scrollHeight * this.scale
      this.offsetX = (cw - iw) / 2
      this.offsetY = (ch - ih) / 2
      this.ready = true
    },
    buildContent(obj) {
      const p = obj.progress || 0
      if (p >= 100) return '已完成'
      if (p >= 60) return '正常'
      if (p >= 30) return '有风险'
      return '已延期'
    },
    statusClass(p) {
      if (p >= 100) return 'status-done'
      if (p >= 60) return 'status-normal'
      if (p >= 30) return 'status-risk'
      return 'status-delayed'
    },
    progressColor(p) {
      if (p >= 100) return '#52c41a'
      if (p >= 60) return '#3370ff'
      if (p >= 30) return '#fa8c16'
      return '#f5222d'
    },
    buildChildren(children) {
      if (!children || children.length === 0) return []
      return children.map((child, idx) => ({
        id: 'child-' + idx + '-' + (child.objectiveId || idx),
        objectiveId: child.objectiveId,
        label: child.objectiveTitle || '',
        content: child.objectiveProgress != null ? this.buildContent({ progress: child.objectiveProgress }) : '',
        userName: child.user ? (child.user.displayName || '') : '',
        userAvatar: child.user ? (child.user.displayName || '').charAt(0) : '',
        userColor: child.user ? (child.user.color || '#999') : '#999',
        userRole: child.user ? (child.user.role || '') : '',
        progress: child.objectiveProgress || 0,
        children: (child.children && child.children.length) ? this.buildChildren(child.children) : []
      }))
    },
    renderContent(h, node) {
      const data = node.data
      const cls = ['diy-wrapper']
      if (node.isCurrent) {
        cls.push('current-select')
      }
      if (node.isLeftChild) {
        cls.push('left-child')
      }
      return h('div', { class: cls }, [
        h('div', { class: 'diy-con-header' }, [
          h('div', {
            class: 'diy-con-avatar',
            style: { background: data.userColor || '#999' }
          }, data.userAvatar || ''),
          h('div', { class: 'diy-con-name' }, data.userName || ''),
          h('div', { class: ['diy-con-status', this.statusClass(data.progress || 0)] }, (data.content || '') + ' ' + (data.progress || 0) + '%')
        ]),
        h('div', { class: 'diy-con-label' }, data.label || '')
      ])
    }
  }
}
</script>

<style scoped>
.alignment-view { padding: 20px 0; }
.alignment-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;
  color: #8f959e;
  font-size: 14px;
  gap: 12px;
}
.loading-spinner {
  width: 32px;
  height: 32px;
  border: 3px solid #e5e7eb;
  border-top-color: #3370ff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}
@keyframes spin {
  to { transform: rotate(360deg); }
}
.alignment-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; }
.alignment-header h2 { font-size: 18px; font-weight: 600; color: #1f2329; }
.alignment-canvas {
  overflow: hidden;
  cursor: grab;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  height: calc(100vh - 160px);
  position: relative;
}
.alignment-canvas:active { cursor: grabbing; }
.alignment-canvas-inner {
  display: inline-block;
  transform-origin: 0 0;
}
</style>

<style>
/* vue-okr-tree 自定义节点样式（非 scoped，需穿透组件） */
.diy-wrapper {
  padding: 8px 12px;
  background: transparent;
  border-radius: 0;
  box-shadow: none;
  width: 260px;
  height: auto;
  box-sizing: border-box;
}
.diy-wrapper.left-child {
  border: none;
}
.diy-wrapper.current-select {
  border: none;
}
.diy-con-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 4px;
}
.diy-con-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 13px;
  font-weight: 500;
  flex-shrink: 0;
}
.diy-con-name {
  font-size: 13px;
  font-weight: 600;
  color: #333;
  line-height: 28px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 0 1 auto;
  min-width: 0;
}
.diy-con-status {
  font-size: 12px;
  padding: 1px 6px;
  border-radius: 8px;
  flex-shrink: 0;
  margin-left: auto;
}
.status-done { background: #f6ffed; color: #52c41a; }
.status-normal { background: #e8f1ff; color: #3370ff; }
.status-risk { background: #fff7e6; color: #fa8c16; }
.status-delayed { background: #fff1f0; color: #f5222d; }
.diy-con-label {
  font-size: 13px;
  color: #333;
  line-height: 1.5;
  margin-bottom: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.horizontal .org-chart-node-label .org-chart-node-label-inner {
  padding: 0;
}
</style>
