<template>
  <div class="okr-card">
    <!-- 对齐到 -->
    <div class="align-section">
      <span class="align-section-label">对齐到</span>
      <template v-if="okr.alignedTo">
        <div class="align-tag"
             :title="okr.alignedTo.objectiveTitle"
             @mouseenter="showPopover($event)" @mouseleave="hidePopover">
          <div class="avatar-mini" :style="{ background: alignedToColor }">{{ alignedToAvatar }}</div>
          <span>{{ okr.alignedTo.superiorName }}</span>
          <span v-if="isOwnOkr" class="remove-align" @click.stop="removeAlignment">×</span>
        </div>
      </template>
      <button v-if="isOwnOkr" class="action-button" @click="openAlignModal" style="padding: 2px 6px; font-size: 11px;">+ 添加对齐</button>
    </div>

    <!-- Objective 标题 -->
    <div class="objective-header">
      <div class="objective-title" :class="{ editable: isOwnOkr }" @click="isOwnOkr && editObjective()">{{ okr.title }}</div>
      <div class="objective-right">
        <div class="objective-meta">
          <div class="meta-item">
            <span class="meta-label">进度</span>
            <strong :style="{ color: progressColor(okr.progress), cursor: isOwnOkr ? 'pointer' : 'default', fontSize: '14px' }" @click="isOwnOkr && openProgressModal(null)">{{ okr.progress }}%</strong>
          </div>
          <div class="meta-item">
            <span class="meta-label">权重</span>
            <span v-if="editingField !== 'weight'" class="meta-value" :class="{ 'meta-value-editable': isOwnOkr }" @click="isOwnOkr && startEditField('weight')">{{ okr.weight }}%</span>
            <input v-else class="inline-edit-input" type="number" v-model.number="editValue" min="0" max="100" step="1"
              @blur="saveField('weight')" @keydown.enter="$event.target.blur()" @keydown.esc="cancelEdit" ref="editInput">
          </div>
          <div class="meta-item">
            <span class="meta-label">总分</span>
            <span v-if="editingField !== 'score'" class="meta-value" :class="{ 'meta-value-editable': isOwnOkr }" @click="isOwnOkr && startEditField('score')">{{ okr.score }}</span>
            <input v-else class="inline-edit-input" type="number" v-model.number="editValue" min="0" max="1" step="0.1"
              @blur="saveField('score')" @keydown.enter="$event.target.blur()" @keydown.esc="cancelEdit" ref="editInput">
          </div>
        </div>
        <div v-if="isOwnOkr" class="objective-actions">
          <button class="action-button" @click="deleteObjective">🗑️ 删除</button>
        </div>
      </div>
    </div>

    <!-- Key Results -->
    <div class="key-results">
      <key-result v-for="(kr, index) in okr.keyResults" :key="kr.id" :kr="kr" :okr-id="okr.id" :index="index" :can-edit="isOwnOkr" />
      <button v-if="isOwnOkr" class="add-kr-button" @click="openKrModal">+ 添加 Key Result</button>
    </div>

    <!-- 进度记录 -->
    <div class="progress-log" :class="{ editable: isOwnOkr }" @click="isOwnOkr && editProgressLog()">
      <div class="progress-log-title"><span>📝</span><span>进度记录</span></div>
      <div v-if="okr.progressLog" class="progress-log-content">{{ okr.progressLog }}</div>
      <div v-else class="progress-log-content" style="color: #999;">{{ isOwnOkr ? '点击添加进度记录...' : '暂无记录' }}</div>
    </div>
  </div>
</template>

<script>
import KeyResult from './KeyResult.vue'

export default {
  name: 'OkrCard',
  components: { KeyResult },
  props: { okr: { type: Object, required: true } },
  data() {
    return { editingField: null, editValue: null }
  },
  computed: {
    isOwnOkr() {
      return this.$store.getters['user/isOwnOkr']
    },
    alignedToAvatar() {
      if (!this.okr.alignedTo) return ''
      const emp = this.$store.getters['user/allUsers'].find(e => e.displayName === this.okr.alignedTo.superiorName)
      return emp ? emp.avatar : this.okr.alignedTo.superiorName.charAt(0)
    },
    alignedToColor() {
      if (!this.okr.alignedTo) return '#999'
      const emp = this.$store.getters['user/allUsers'].find(e => e.displayName === this.okr.alignedTo.superiorName)
      return emp ? emp.color : '#999'
    }
  },
  methods: {
    progressColor(p) {
      if (p >= 100) return '#52c41a'
      if (p >= 60) return '#3370ff'
      if (p >= 30) return '#fa8c16'
      return '#f5222d'
    },
    editObjective() {
      this.$root.$emit('open-objective-modal', this.okr.id)
    },
    deleteObjective() {
      if (confirm('确定要删除这个目标吗？')) {
        this.$store.dispatch('okr/deleteObjective', this.okr.id)
        this.$root.$emit('show-toast', '目标已删除')
      }
    },
    openProgressModal(krId) {
      this.$root.$emit('open-progress-modal', { okrId: this.okr.id, krId })
    },
    openKrModal() {
      this.$root.$emit('open-kr-modal', { okrId: this.okr.id })
    },
    openAlignModal() {
      this.$root.$emit('open-align-modal', this.okr.id)
    },
    showPopover(event) {
      if (!this.okr.alignedTo) return
      this.$root.$emit('show-align-popover', {
        event,
        okrId: this.okr.id,
        alignedTo: this.okr.alignedTo
      })
    },
    hidePopover() {
      this.$root.$emit('hide-align-popover')
    },
    removeAlignment() {
      this.$store.dispatch('alignment/removeAlignment', { objectiveId: this.okr.id })
      this.$root.$emit('show-toast', '已移除对齐')
    },
    startEditField(field) {
      this.editingField = field
      this.editValue = this.okr[field]
      this.$nextTick(() => { if (this.$refs.editInput) { this.$refs.editInput.focus(); this.$refs.editInput.select() } })
    },
    saveField(field) {
      const isWeight = field === 'weight'
      let val = this.editValue
      if (isNaN(val)) val = isWeight ? 100 : 0
      if (isWeight) val = Math.min(100, Math.max(0, val))
      else val = Math.min(1, Math.max(0, Math.round(val * 10) / 10))
      this.$store.dispatch('okr/editField', { okrId: this.okr.id, field, value: val })
      this.editingField = null
      this.$root.$emit('show-toast', isWeight ? `权重已更新为 ${val}%` : `总分已更新为 ${val}`)
    },
    cancelEdit() { this.editingField = null },
    editProgressLog() {
      const newLog = prompt('编辑进度记录：', this.okr.progressLog || '')
      if (newLog !== null) {
      this.$store.dispatch('okr/editField', { okrId: this.okr.id, field: 'progressLog', value: newLog })
        this.$root.$emit('show-toast', '进度记录已更新')
      }
    }
  }
}
</script>

<style scoped>
.okr-card {
  background: #fff; border-radius: 12px; padding: 24px;
  margin-bottom: 20px; box-shadow: 0 1px 3px rgba(0,0,0,0.05); position: relative;
}
.align-section { display: flex; align-items: center; gap: 6px; flex-wrap: wrap; margin-bottom: 8px; padding: 4px 0; }
.align-section-label { font-size: 11px; color: #999; flex-shrink: 0; }
.align-tag {
  display: inline-flex; align-items: center; gap: 4px;
  padding: 2px 8px; background: #f5f7fa; border-radius: 12px;
  font-size: 12px; border: 1px solid #e5e7eb; transition: all 0.2s; cursor: default;
}
.align-tag:hover { background: #e8f1ff; border-color: #3370ff; }
.avatar-mini {
  width: 20px; height: 20px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-weight: 500; font-size: 10px; flex-shrink: 0;
}
.remove-align { color: #999; font-size: 14px; line-height: 1; cursor: pointer; padding: 0 2px; display: none; }
.align-tag:hover .remove-align { display: inline; }
.remove-align:hover { color: #f5222d; }
.objective-header { display: flex; align-items: center; justify-content: space-between; gap: 16px; margin-bottom: 16px; }
.objective-title {
  font-size: 18px; font-weight: 600; color: #333; flex: 1;
  padding: 4px 8px; margin-left: -8px;
  border-radius: 4px; line-height: 1.5;
}
.objective-title.editable { cursor: pointer; transition: background 0.2s; }
.objective-title.editable:hover { background: #f5f7fa; }
.objective-right { display: flex; align-items: center; gap: 12px; flex-shrink: 0; }
.objective-actions { display: flex; gap: 8px; }
.action-button {
  padding: 6px 12px; background: #f5f7fa; border: 1px solid #e5e7eb;
  border-radius: 4px; cursor: pointer; font-size: 13px; transition: all 0.3s;
}
.action-button:hover { background: #e8f1ff; border-color: #3370ff; }
.objective-meta { display: flex; gap: 12px; }
.meta-item { display: flex; align-items: center; gap: 4px; white-space: nowrap; }
.meta-label { font-size: 13px; color: #999; }
.meta-value { font-size: 14px; font-weight: 600; color: #333; }
.meta-value-editable {
  cursor: pointer; padding: 2px 6px; border-radius: 4px;
  border: 1px solid transparent; transition: all 0.15s;
}
.meta-value-editable:hover { background: #f5f7fa; border-color: #d9d9d9; }
.inline-edit-input {
  width: 52px; padding: 2px 6px; border: 1px solid #3370ff;
  border-radius: 4px; font-size: 14px; font-weight: 600;
  color: #333; outline: none; box-shadow: 0 0 0 2px rgba(51,112,255,0.1); text-align: center;
}
.key-results { border-top: 1px solid #e5e7eb; padding-top: 16px; }
.add-kr-button {
  width: 100%; padding: 12px; background: #fff;
  border: 1px dashed #d9d9d9; border-radius: 8px;
  cursor: pointer; font-size: 14px; color: #666; transition: all 0.3s;
}
.add-kr-button:hover { border-color: #3370ff; color: #3370ff; background: #e8f1ff; }
.progress-log { margin-top: 16px; padding: 16px; background: #fafbfc; border-radius: 8px; }
.progress-log.editable { cursor: pointer; }
.progress-log-title { font-size: 14px; font-weight: 600; margin-bottom: 8px; display: flex; align-items: center; gap: 8px; }
.progress-log-content {
  font-size: 13px; color: #666; line-height: 1.6;
  padding: 4px 8px; margin-left: -8px; border-radius: 4px;
}
.progress-log.editable .progress-log-content { transition: background 0.2s; }
.progress-log.editable .progress-log-content:hover { background: #fff; }
</style>
