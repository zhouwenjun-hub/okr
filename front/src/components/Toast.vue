<template>
  <div class="toast" :class="{ show: visible }">{{ message }}</div>
</template>

<script>
import { mapState } from 'vuex'

export default {
  name: 'Toast',
  data() {
    return { visible: false, message: '', timer: null }
  },
  created() {
    this.$root.$on('show-toast', this.show)
  },
  beforeDestroy() {
    this.$root.$off('show-toast', this.show)
  },
  methods: {
    show(msg) {
      this.message = msg
      this.visible = true
      clearTimeout(this.timer)
      this.timer = setTimeout(() => { this.visible = false }, 2000)
    }
  }
}
</script>

<style scoped>
.toast {
  position: fixed; top: 80px; right: 24px;
  background: #333; color: #fff;
  padding: 12px 20px; border-radius: 8px;
  z-index: 2000; animation: toastSlideIn 0.3s;
  display: none;
}
.toast.show { display: block; }
</style>
