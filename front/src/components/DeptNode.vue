<template>
  <div class="dept-node">
    <div class="dept-node-row" :class="{ selected: isSelected }" :style="{ paddingLeft: depth * 16 + 'px' }">
      <span class="dept-node-arrow" :class="{ expanded: expanded && hasChildren }" @click="toggle">
        <template v-if="hasChildren">&#9654;</template>
        <template v-else>&nbsp;&nbsp;</template>
      </span>
      <span class="dept-node-name" @click="select">{{ node.name }}</span>
      <span v-if="node.leaderName" class="dept-node-leader">{{ node.leaderName }}</span>
      <button class="dept-node-add" @click.stop="addChild" title="添加子部门">+</button>
    </div>
    <div v-if="expanded && hasChildren">
      <dept-node
        v-for="child in node.children"
        :key="child.id"
        :node="child"
        :selected-id="selectedId"
        :depth="depth + 1"
        @select="$emit('select', $event)"
        @add-child="$emit('add-child', $event)"
      />
    </div>
  </div>
</template>

<script>
export default {
  name: 'DeptNode',
  props: {
    node: Object,
    selectedId: Number,
    depth: { type: Number, default: 0 }
  },
  data() {
    return { expanded: true }
  },
  computed: {
    hasChildren() {
      return this.node.children && this.node.children.length > 0
    },
    isSelected() {
      return this.node.id === this.selectedId
    }
  },
  methods: {
    toggle() {
      this.expanded = !this.expanded
    },
    select() {
      this.$emit('select', this.node.id)
    },
    addChild() {
      this.$emit('add-child', this.node)
    }
  }
}
</script>

<style scoped>
.dept-node-row {
  display: flex; align-items: center; gap: 4px;
  padding: 6px 8px; border-radius: 6px; cursor: pointer; font-size: 14px;
  transition: background 0.2s;
}
.dept-node-row:hover { background: #f5f7fa; }
.dept-node-row.selected { background: #e8f1ff; color: #3370ff; }
.dept-node-arrow {
  font-size: 10px; width: 16px; text-align: center; color: #999;
  display: inline-block; transition: transform 0.2s;
}
.dept-node-arrow.expanded { transform: rotate(90deg); }
.dept-node-name { flex: 1; }
.dept-node-leader { font-size: 12px; color: #999; }
.dept-node-add {
  background: none; border: 1px solid #d9d9d9; border-radius: 4px;
  font-size: 12px; cursor: pointer; padding: 0 6px; color: #666;
  display: none;
}
.dept-node-row:hover .dept-node-add { display: inline-block; }
.dept-node-add:hover { border-color: #3370ff; color: #3370ff; }
</style>
