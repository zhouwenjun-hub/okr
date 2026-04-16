<template>
  <div class="modal-overlay" v-if="visible" @click.self="close">
    <div class="modal-content">
      <div class="modal-header">
        <div class="modal-title">{{ isEdit ? '编辑目标' : '添加目标' }}</div>
        <button class="modal-close" @click="close">&times;</button>
      </div>
      <div class="modal-body">
        <div class="form-group">
          <label class="form-label">目标标题</label>
          <input class="form-input" v-model="title" placeholder="请输入目标标题" ref="titleInput" @keydown.enter="save">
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
  name: 'ObjectiveModal',
  data() {
    return { visible: false, isEdit: false, okrId: null, title: '' }
  },
  mounted() {
    this.$root.$on('open-objective-modal', this.open)
  },
  beforeDestroy() {
    this.$root.$off('open-objective-modal', this.open)
  },
  methods: {
    open(okrId) {
      if (okrId) {
        this.isEdit = true
        this.okrId = okrId
        const okr = this.$store.state.okr.currentOkrData.find(o => o.id === okrId)
        this.title = okr ? okr.title : ''
      } else {
        this.isEdit = false
        this.okrId = null
        this.title = ''
      }
      this.visible = true
      this.$nextTick(() => { if (this.$refs.titleInput) this.$refs.titleInput.focus() })
    },
    close() { this.visible = false },
    save() {
      if (!this.title.trim()) { this.$root.$emit('show-toast', '请输入目标标题'); return }
      if (this.isEdit) {
        this.$store.dispatch('okr/editObjective', { okrId: this.okrId, title: this.title.trim() })
        this.$root.$emit('show-toast', '目标已更新')
      } else {
        this.$store.dispatch('okr/addObjective', this.title.trim())
        this.$root.$emit('show-toast', '目标已添加')
      }
      this.close()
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
  background: #fff; border-radius: 12px; width: 480px; max-width: 90vw;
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
.modal-footer {
  display: flex; justify-content: flex-end; gap: 12px;
  padding: 16px 24px; border-top: 1px solid #f0f0f0;
}
.form-group { margin-bottom: 16px; }
.form-group:last-child { margin-bottom: 0; }
.form-label { display: block; font-size: 13px; color: #666; margin-bottom: 6px; }
.form-input {
  width: 100%; padding: 8px 12px; border: 1px solid #d9d9d9;
  border-radius: 6px; font-size: 14px; outline: none; transition: all 0.3s;
}
.form-input:focus { border-color: #3370ff; box-shadow: 0 0 0 2px rgba(51,112,255,0.1); }
.btn {
  padding: 8px 20px; border-radius: 6px; cursor: pointer;
  font-size: 14px; border: 1px solid #d9d9d9; transition: all 0.3s;
}
.btn-cancel { background: #fff; color: #666; }
.btn-cancel:hover { border-color: #3370ff; color: #3370ff; }
.btn-primary { background: #3370ff; color: #fff; border-color: #3370ff; }
.btn-primary:hover { background: #0052d9; }
</style>
