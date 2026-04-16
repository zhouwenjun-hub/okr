<template>
  <div class="kr-item">
    <div class="kr-number">{{ index + 1 }}</div>
    <div class="kr-content">
      <div class="kr-title" :class="{ editable: isOwnOkr }" @click="isOwnOkr && editKr()">{{ kr.title }}</div>
    </div>
    <div class="kr-meta">
      <div class="kr-meta-item">
        <span>进度</span>
        <strong :style="{ color: progressColor(kr.progress), cursor: isOwnOkr ? 'pointer' : 'default' }" @click="isOwnOkr && openProgressModal()">{{ kr.progress }}%</strong>
      </div>
      <div class="kr-meta-item">
        <span>权重</span>
        <strong v-if="editingField !== 'weight'" class="kr-value" :class="{ 'kr-value-editable': isOwnOkr }" @click="isOwnOkr && startEditField('weight')">{{ kr.weight }}%</strong>
        <input v-else class="kr-inline-edit-input" type="number" v-model.number="editValue" min="0" max="100" step="0.1"
          @blur="saveField('weight')" @keydown.enter="$event.target.blur()" @keydown.esc="cancelEdit" ref="editInput">
      </div>
      <div class="kr-meta-item">
        <span>得分</span>
        <strong v-if="editingField !== 'score'" class="kr-value" :class="{ 'kr-value-editable': isOwnOkr }" @click="isOwnOkr && startEditField('score')">{{ kr.score }}</strong>
        <input v-else class="kr-inline-edit-input" type="number" v-model.number="editValue" min="0" max="1" step="0.1"
          @blur="saveField('score')" @keydown.enter="$event.target.blur()" @keydown.esc="cancelEdit" ref="editInput">
      </div>
    </div>
    <div v-if="isOwnOkr" class="kr-actions">
      <button class="kr-action-btn" @click="deleteKr">删除</button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'KeyResult',
  props: {
    kr: { type: Object, required: true },
    okrId: { type: Number, required: true },
    index: { type: Number, required: true },
    canEdit: { type: Boolean, default: true }
  },
  data() { return { editingField: null, editValue: null } },
  computed: {
    isOwnOkr() {
      return this.$store.getters['user/isOwnOkr']
    }
  },
  methods: {
    progressColor(p) {
      if (p >= 100) return '#52c41a'
      if (p >= 60) return '#3370ff'
      if (p >= 30) return '#fa8c16'
      return '#f5222d'
    },
    editKr() { this.$root.$emit('open-kr-modal', { okrId: this.okrId, krId: this.kr.id }) },
    openProgressModal() { this.$root.$emit('open-progress-modal', { okrId: this.okrId, krId: this.kr.id }) },
    deleteKr() {
      if (confirm('确定要删除这个关键结果吗？')) {
        this.$store.dispatch('okr/deleteKr', { okrId: this.okrId, krId: this.kr.id })
        this.$root.$emit('show-toast', '关键结果已删除')
      }
    },
    startEditField(field) {
      this.editingField = field
      this.editValue = this.kr[field]
      this.$nextTick(() => { if (this.$refs.editInput) { this.$refs.editInput.focus(); this.$refs.editInput.select() } })
    },
    saveField(field) {
      const isWeight = field === 'weight'
      let val = this.editValue
      if (isNaN(val)) val = isWeight ? 33.3 : 0
      if (isWeight) val = Math.min(100, Math.max(0, Math.round(val * 10) / 10))
      else val = Math.min(1, Math.max(0, Math.round(val * 10) / 10))
      this.$store.dispatch('okr/editField', { okrId: this.okrId, krId: this.kr.id, field, value: val })
      this.editingField = null
      this.$root.$emit('show-toast', isWeight ? `权重已更新为 ${val}%` : `得分已更新为 ${val}`)
    },
    cancelEdit() { this.editingField = null }
  }
}
</script>

<style scoped>
.kr-item {
  display: flex; align-items: center; gap: 16px;
  padding: 12px 16px; margin-bottom: 8px;
  background: #fafbfc; border-radius: 8px; transition: all 0.3s; position: relative;
}
.kr-item:hover { background: #f5f7fa; }
.kr-number {
  width: 24px; height: 24px; background: #3370ff; color: #fff;
  border-radius: 50%; display: flex; align-items: center;
  justify-content: center; font-size: 12px; font-weight: 600; flex-shrink: 0;
}
.kr-content { flex: 1; min-width: 0; }
.kr-title {
  font-size: 14px; line-height: 1.5;
  padding: 2px 8px; margin-left: -8px; border-radius: 4px;
}
.kr-title.editable { cursor: pointer; transition: background 0.2s; }
.kr-title.editable:hover { background: #fff; }
.kr-meta { display: flex; gap: 12px; font-size: 12px; color: #999; flex-shrink: 0; align-items: center; }
.kr-meta-item { display: flex; align-items: center; gap: 2px; white-space: nowrap; }
.kr-actions { flex-shrink: 0; display: flex; align-items: center; }
.kr-action-btn {
  padding: 4px 8px; background: #fff; border: 1px solid #e5e7eb;
  border-radius: 4px; cursor: pointer; font-size: 12px; margin-left: 4px; transition: all 0.2s;
}
.kr-action-btn:hover { background: #3370ff; color: #fff; border-color: #3370ff; }
.kr-value { font-size: 13px; font-weight: 600; }
.kr-value-editable {
  cursor: pointer; padding: 0 4px; border-radius: 3px;
  border: 1px solid transparent; transition: all 0.15s;
}
.kr-value-editable:hover { background: #f5f7fa; border-color: #d9d9d9; }
.kr-inline-edit-input {
  width: 48px; padding: 0 4px; border: 1px solid #3370ff;
  border-radius: 3px; font-size: 13px; font-weight: 600;
  outline: none; box-shadow: 0 0 0 2px rgba(51,112,255,0.1); text-align: center;
}
</style>
