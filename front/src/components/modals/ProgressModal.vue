<template>
  <div class="modal-overlay" v-if="visible" @click.self="close">
    <div class="modal-content">
      <div class="modal-header">
        <div class="modal-title">编辑进度</div>
        <button class="modal-close" @click="close">&times;</button>
      </div>
      <div class="modal-body">
        <div class="progress-display">
          <span class="progress-value" :style="{ color: progressColor(progress) }">{{ progress }}%</span>
        </div>
        <div class="progress-slider-wrap">
          <input type="range" class="progress-slider" v-model.number="progress" min="0" max="100" step="1">
        </div>
        <div class="progress-labels">
          <span>0%</span><span>50%</span><span>100%</span>
        </div>
      </div>
      <div class="modal-footer">
        <button class="btn btn-cancel" @click="close">取消</button>
        <button class="btn btn-primary" @click="save">确定</button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ProgressModal',
  data() {
    return { visible: false, okrId: null, krId: null, progress: 0 }
  },
  mounted() {
    this.$root.$on('open-progress-modal', this.open)
  },
  beforeDestroy() {
    this.$root.$off('open-progress-modal', this.open)
  },
  methods: {
    open({ okrId, krId }) {
      this.okrId = okrId
      this.krId = krId || null
      const okr = this.$store.state.okr.currentOkrData.find(o => o.id === okrId)
      if (krId) {
        const kr = okr ? okr.keyResults.find(k => k.id === krId) : null
        this.progress = kr ? kr.progress : 0
      } else {
        this.progress = okr ? okr.progress : 0
      }
      this.visible = true
    },
    close() { this.visible = false },
    save() {
      this.$store.dispatch('okr/editProgress', { okrId: this.okrId, krId: this.krId, progress: this.progress })
      this.$root.$emit('show-toast', '进度已更新')
      this.close()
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
.modal-overlay {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.4); display: flex; align-items: center;
  justify-content: center; z-index: 1000;
}
.modal-content {
  background: #fff; border-radius: 12px; width: 400px; max-width: 90vw;
  box-shadow: 0 8px 24px rgba(0,0,0,0.15); animation: modalSlideIn 0.3s ease;
}
.modal-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 20px 24px; border-bottom: 1px solid #f0f0f0;
}
.modal-title { font-size: 16px; font-weight: 600; color: #1f2329; }
.modal-close {
  background: none; border: none; font-size: 20px; color: #999;
  cursor: pointer; padding: 0 4px; line-height: 1;
}
.modal-close:hover { color: #333; }
.modal-body { padding: 24px; }
.progress-display { text-align: center; margin-bottom: 20px; }
.progress-value { font-size: 36px; font-weight: 700; }
.progress-slider-wrap { padding: 0 8px; }
.progress-slider {
  width: 100%; -webkit-appearance: none; height: 6px;
  border-radius: 3px; background: #e5e7eb; outline: none;
  cursor: pointer;
}
.progress-slider::-webkit-slider-thumb {
  -webkit-appearance: none; width: 18px; height: 18px;
  border-radius: 50%; background: #3370ff; cursor: pointer;
  border: 2px solid #fff; box-shadow: 0 1px 4px rgba(0,0,0,0.2);
}
.progress-labels {
  display: flex; justify-content: space-between;
  font-size: 12px; color: #999; margin-top: 8px;
}
.modal-footer {
  display: flex; justify-content: flex-end; gap: 12px;
  padding: 16px 24px; border-top: 1px solid #f0f0f0;
}
.btn {
  padding: 8px 20px; border-radius: 6px; cursor: pointer;
  font-size: 14px; border: 1px solid #d9d9d9; transition: all 0.3s;
}
.btn-cancel { background: #fff; color: #666; }
.btn-cancel:hover { border-color: #3370ff; color: #3370ff; }
.btn-primary { background: #3370ff; color: #fff; border-color: #3370ff; }
.btn-primary:hover { background: #0052d9; }
</style>
