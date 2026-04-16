<template>
  <div id="app-root">
    <app-header v-if="$store.getters['auth/isAuthenticated'] && $route.name !== 'login'" />
    <sidebar v-if="$route.name === 'okr' && $store.getters['auth/isAuthenticated']" />    <main class="main-content" :class="{ 'no-sidebar': $route.name !== 'okr' }">
      <router-view />
    </main>
    <objective-modal />
    <kr-modal />
    <progress-modal />
    <align-modal />
    <toast />
    <align-popover />
  </div>
</template>

<script>
import AppHeader from './components/AppHeader.vue'
import Sidebar from './components/Sidebar.vue'
import ObjectiveModal from './components/modals/ObjectiveModal.vue'
import KrModal from './components/modals/KrModal.vue'
import ProgressModal from './components/modals/ProgressModal.vue'
import AlignModal from './components/modals/AlignModal.vue'
import Toast from './components/Toast.vue'
import AlignPopover from './components/AlignPopover.vue'

export default {
  name: 'App',
  components: { AppHeader, Sidebar, ObjectiveModal, KrModal, ProgressModal, AlignModal, Toast, AlignPopover },
  data() {
    return {}
  }
}
</script>

<style scoped>
.main-content {
  margin-left: 280px;
  margin-top: 60px;
  padding: 24px;
  min-height: calc(100vh - 60px);
}
.main-content.no-sidebar {
  margin-left: 0;
}
</style>
