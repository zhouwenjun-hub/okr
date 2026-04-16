<template>
  <header class="header">
    <div class="logo">
      <div class="logo-icon">O</div>
      <div class="logo-text">OKR</div>
    </div>
    <nav class="nav-menu">
      <router-link to="/okr" class="nav-item" :class="{ active: $route.name === 'okr' }">OKR</router-link>
      <router-link to="/alignment" class="nav-item" :class="{ active: $route.name === 'alignment' }">对齐视图</router-link>
      <router-link to="/dashboard" class="nav-item" :class="{ active: $route.name === 'dashboard' }">数据看板</router-link>
      <router-link v-if="isAdmin" to="/system" class="nav-item" :class="{ active: isSystemActive }">系统管理</router-link>
    </nav>
    <div class="header-right">
      <div class="period-selector" v-click-outside="closePeriodDropdown">
        <div class="period-trigger" @click="periodDropdownOpen = !periodDropdownOpen">
          <span class="period-label">{{ currentPeriodLabel }}</span>
          <span class="period-arrow" :class="{ open: periodDropdownOpen }">▾</span>
        </div>
        <div class="period-dropdown" :class="{ active: periodDropdownOpen }">
          <div v-for="period in periods" :key="period.id"
               class="period-dropdown-item" :class="{ active: currentPeriodId === period.id }"
               @click="selectPeriod(period)">
            {{ period.name }}
          </div>
        </div>
      </div>
      <div class="user-info">
        <div class="user-avatar" :style="{ background: (currentUser && currentUser.color) || '#3370ff' }">
          {{ (currentUser && currentUser.avatar) || 'U' }}
        </div>
        <span class="user-name">{{ (currentUser && currentUser.displayName) || '' }}</span>
      </div>
      <button class="logout-btn" @click="handleLogout">退出</button>
    </div>
  </header>
</template>

<script>
import { mapGetters, mapActions } from 'vuex'

export default {
  name: 'AppHeader',
  data() {
    return { periodDropdownOpen: false }
  },
  computed: {
    ...mapGetters('auth', ['currentUser', 'isAdmin']),
    ...mapGetters('okr', ['currentPeriod', 'periods']),
    currentPeriodId() {
      return this.currentPeriod ? this.currentPeriod.id : null
    },
    currentPeriodLabel() {
      return this.currentPeriod ? this.currentPeriod.name : '选择周期'
    },
    isSystemActive() {
      return this.$route.path.startsWith('/system')
    }
  },
  methods: {
    ...mapActions('auth', ['logout']),
    ...mapActions('okr', ['switchPeriod']),
    handleLogout() {
      this.logout()
      this.$router.push('/login')
    },
    selectPeriod(period) {
      this.switchPeriod(period.id)
      this.periodDropdownOpen = false
    },
    closePeriodDropdown() { this.periodDropdownOpen = false }
  },
  directives: {
    'click-outside': {
      bind(el, binding) {
        el._clickOutside = (e) => {
          if (!el.contains(e.target)) binding.value()
        }
        document.addEventListener('click', el._clickOutside)
      },
      unbind(el) {
        document.removeEventListener('click', el._clickOutside)
      }
    }
  }
}
</script>

<style scoped>
.header {
  background: #fff;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
  position: fixed;
  top: 0; left: 0; right: 0;
  z-index: 100;
}
.logo { display: flex; align-items: center; gap: 12px; }
.logo-icon {
  width: 32px; height: 32px;
  background: linear-gradient(135deg, #3370ff, #0052d9);
  border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-weight: bold; font-size: 18px;
}
.logo-text { font-size: 18px; font-weight: 600; }
.nav-menu { display: flex; gap: 32px; }
.nav-item {
  padding: 8px 16px; cursor: pointer; color: #666;
  transition: all 0.3s; border-radius: 4px; text-decoration: none;
}
.nav-item:hover { background: #f5f7fa; color: #3370ff; }
.nav-item.active { color: #3370ff; font-weight: 600; }
.header-right { display: flex; align-items: center; gap: 16px; }
.period-selector { position: relative; }
.period-trigger {
  display: flex; align-items: center; gap: 6px;
  padding: 6px 12px; background: #f5f7fa; border: 1px solid #e5e7eb;
  border-radius: 6px; cursor: pointer; font-size: 13px; color: #333;
  transition: all 0.2s; white-space: nowrap;
}
.period-trigger:hover { border-color: #3370ff; background: #e8f1ff; }
.period-label { font-size: 13px; }
.period-arrow { font-size: 12px; color: #999; transition: transform 0.2s; }
.period-arrow.open { transform: rotate(180deg); }
.period-dropdown {
  position: absolute; top: 40px; right: 0; min-width: 200px;
  background: #fff; border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.12), 0 0 1px rgba(0,0,0,0.1);
  z-index: 1000; opacity: 0; visibility: hidden;
  transform: translateY(-6px); transition: all 0.2s;
  overflow: hidden; padding: 4px 0;
}
.period-dropdown.active { opacity: 1; visibility: visible; transform: translateY(0); }
.period-dropdown-item {
  padding: 10px 16px; cursor: pointer; font-size: 13px; color: #333;
  transition: all 0.15s; white-space: nowrap;
}
.period-dropdown-item:hover { background: #f5f7fa; }
.period-dropdown-item.active { color: #3370ff; font-weight: 600; background: #e8f1ff; }
.user-info { display: flex; align-items: center; gap: 8px; }
.user-avatar {
  width: 32px; height: 32px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-weight: 500; font-size: 13px;
}
.user-name { font-size: 14px; color: #333; font-weight: 500; }
.logout-btn {
  padding: 6px 16px; background: none; border: 1px solid #d9d9d9;
  border-radius: 4px; font-size: 13px; color: #666; cursor: pointer;
  transition: all 0.2s;
}
.logout-btn:hover { color: #ff4d4f; border-color: #ff4d4f; }
</style>
