<template>
  <div class="attention-item">
    <span class="attention-tag">建议关注</span>
    <div class="attention-content">
      <div class="attention-title">{{ item.title }}</div>
      <div class="attention-desc">{{ item.description }}</div>
      <div class="attention-suggestion">{{ item.suggestion }}</div>
    </div>
    <button class="dismiss-btn" @click="$emit('dismiss', item.id)">忽略</button>
  </div>
</template>

<script>
export default {
  name: 'AttentionItem',
  props: {
    item: { type: Object, required: true }
  }
}
</script>

<style scoped>
.attention-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 0;
  border-bottom: 1px solid #f0f0f0;
}
.attention-item:last-child {
  border-bottom: none;
}
.attention-tag {
  flex-shrink: 0;
  background: #fff7e6;
  color: #fa8c16;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  border: 1px solid #ffe7ba;
  white-space: nowrap;
  margin-top: 2px;
}
.attention-content {
  flex: 1;
}
.attention-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}
.attention-desc {
  font-size: 13px;
  color: #666;
  margin-bottom: 4px;
}
.attention-suggestion {
  font-size: 12px;
  color: #999;
}
.dismiss-btn {
  flex-shrink: 0;
  background: none;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  color: #999;
  font-size: 12px;
  padding: 4px 12px;
  cursor: pointer;
  white-space: nowrap;
  margin-top: 2px;
}
.dismiss-btn:hover {
  color: #3370ff;
  border-color: #3370ff;
}
</style>
