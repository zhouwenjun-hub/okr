<template>
  <div class="align-popover" v-if="visible" :style="popoverStyle" @mouseenter="keepShow" @mouseleave="scheduleHide">
    <div class="popover-header">
      <div class="popover-avatar" :style="{ background: employeeColor }">{{ employeeAvatar }}</div>
      <div class="popover-info">
        <div class="popover-name">{{ employeeName }}</div>
      </div>
    </div>
    <div class="popover-objectives">
      <div v-for="(obj, i) in objectives" :key="i" class="popover-obj-item">
        <div class="popover-obj-title">{{ obj }}</div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'AlignPopover',
  data() {
    return {
      visible: false,
      employeeName: '',
      employeeAvatar: '',
      employeeColor: '',
      objectives: [],
      posX: 0,
      posY: 0,
      hideTimer: null
    }
  },
  computed: {
    popoverStyle() {
      return {
        left: this.posX + 'px',
        top: this.posY + 'px'
      }
    }
  },
  mounted() {
    this.$root.$on('show-align-popover', this.show)
    this.$root.$on('hide-align-popover', this.hide)
  },
  beforeDestroy() {
    this.$root.$off('show-align-popover', this.show)
    this.$root.$off('hide-align-popover', this.hide)
    clearTimeout(this.hideTimer)
  },
  methods: {
    show({ event, okrId, alignedTo }) {
      clearTimeout(this.hideTimer)
      if (!alignedTo) return
      const allUsers = this.$store.getters['user/allUsers']
      const emp = allUsers.find(e => e.displayName === alignedTo.superiorName)
      this.employeeName = alignedTo.superiorName
      this.employeeAvatar = emp ? emp.avatar : alignedTo.superiorName.charAt(0)
      this.employeeColor = emp ? emp.color : '#999'
      this.objectives = [alignedTo.objectiveTitle]
      const rect = event.target.getBoundingClientRect()
      this.posX = rect.right + 8
      this.posY = rect.top
      this.visible = true
    },
    hide() {
      this.hideTimer = setTimeout(() => { this.visible = false }, 150)
    },
    keepShow() {
      clearTimeout(this.hideTimer)
    },
    scheduleHide() {
      this.hideTimer = setTimeout(() => { this.visible = false }, 150)
    }
  }
}
</script>

<style scoped>
.align-popover {
  position: fixed; z-index: 900; background: #fff; border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.12); border: 1px solid #e5e7eb;
  min-width: 200px; max-width: 320px; padding: 12px;
}
.popover-header { display: flex; align-items: center; gap: 10px; margin-bottom: 10px; }
.popover-avatar {
  width: 32px; height: 32px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 14px; font-weight: 500; flex-shrink: 0;
}
.popover-name { font-size: 14px; font-weight: 600; color: #333; }
.popover-objectives { display: flex; flex-direction: column; gap: 6px; }
.popover-obj-item {
  padding: 8px 10px; background: #f5f7fa; border-radius: 6px;
  font-size: 13px; color: #666; line-height: 1.5;
}
</style>
