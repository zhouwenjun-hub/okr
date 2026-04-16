<template>
  <div class="okr-view">
    <div class="okr-container">
      <okr-card v-for="okr in objectives" :key="okr.id" :okr="okr" />
    </div>
    <button v-if="canEdit" class="add-objective-button" @click="openObjectiveModal()">+ 添加 Objective</button>
    <comments />
  </div>
</template>

<script>
import { mapGetters, mapActions } from 'vuex'
import OkrCard from '@/components/OkrCard.vue'
import Comments from '@/components/Comments.vue'

export default {
  name: 'OkrView',
  components: { OkrCard, Comments },
  computed: {
    ...mapGetters('okr', ['currentObjectives']),
    objectives() { return this.currentObjectives },
    canEdit() {
      return this.$store.state.user.currentUser.name === this.$store.state.okr.viewingUser
    }
  },
  methods: {
    openObjectiveModal() {
      this.$root.$emit('open-objective-modal')
    }
  }
}
</script>

<style scoped>
.okr-view { padding: 0; }
.add-objective-button {
  width: 100%; padding: 16px; background: #fff;
  border: 1px dashed #d9d9d9; border-radius: 12px;
  cursor: pointer; font-size: 15px; color: #666;
  transition: all 0.3s; margin-top: 20px;
}
.add-objective-button:hover { border-color: #3370ff; color: #3370ff; background: #e8f1ff; }
</style>
