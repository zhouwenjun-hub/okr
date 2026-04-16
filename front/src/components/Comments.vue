<template>
  <div class="comments-section">
    <div class="comments-title">评论</div>
    <div class="comment-item" v-for="c in comments" :key="c.id">
      <div class="comment-header">
        <div class="comment-avatar" :style="{ background: c.userAvatar ? null : '#3370ff', backgroundColor: getAvatarColor(c) }">{{ c.userAvatar || (c.userName && c.userName.charAt(0)) || '?' }}</div>
        <div>
          <div class="comment-user">{{ c.userName || '' }}</div>
          <div class="comment-time">{{ formatTime(c.createdAt) }}</div>
        </div>
      </div>
      <div class="comment-content">{{ c.content }}</div>
    </div>
    <div class="comment-input-box">
      <textarea class="comment-input" placeholder="添加评论..." v-model="newComment"></textarea>
      <button class="comment-submit" @click="submitComment">发布</button>
    </div>
  </div>
</template>

<script>
import { mapState, mapGetters } from 'vuex'

export default {
  name: 'Comments',
  data() { return { newComment: '' } },
  computed: {
    ...mapState('comment', ['currentComments']),
    ...mapGetters('okr', ['currentPeriodId']),
    ...mapGetters('user', ['effectiveUserId']),
    comments() { return this.currentComments }
  },
  methods: {
    getAvatarColor(c) {
      // Try to find user color from allUsers
      const user = this.$store.getters['user/allUsers'].find(u => u.id === c.userId)
      return user ? user.color : '#3370ff'
    },
    formatTime(createdAt) {
      if (!createdAt) return ''
      const d = new Date(createdAt)
      return `${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
    },
    submitComment() {
      if (!this.newComment.trim()) { this.$root.$emit('show-toast', '请输入评论内容'); return }
      const periodId = this.currentPeriodId
      const targetUserId = this.effectiveUserId
      this.$store.dispatch('comment/submitComment', {
        targetUserId,
        content: this.newComment.trim(),
        periodId
      })
      this.newComment = ''
      this.$root.$emit('show-toast', '评论已发布')
    }
  }
}
</script>

<style scoped>
.comments-section {
  background: #fff; border-radius: 12px; padding: 24px;
  margin-top: 20px; box-shadow: 0 1px 3px rgba(0,0,0,0.05);
}
.comments-title { font-size: 16px; font-weight: 600; margin-bottom: 20px; }
.comment-item { padding: 16px 0; border-bottom: 1px solid #f5f7fa; }
.comment-header { display: flex; align-items: center; gap: 12px; margin-bottom: 8px; }
.comment-avatar {
  width: 32px; height: 32px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-weight: 500; font-size: 12px;
}
.comment-user { font-size: 14px; font-weight: 500; }
.comment-time { font-size: 12px; color: #999; }
.comment-content { margin-left: 44px; font-size: 14px; line-height: 1.6; color: #666; }
.comment-input-box { margin-top: 16px; position: relative; }
.comment-input {
  width: 100%; min-height: 60px; padding: 12px; padding-right: 80px;
  border: 1px solid #e5e7eb; border-radius: 8px; font-size: 14px;
  outline: none; resize: vertical; transition: all 0.3s;
}
.comment-input:focus { border-color: #3370ff; box-shadow: 0 0 0 3px rgba(51,112,255,0.1); }
.comment-submit {
  position: absolute; right: 12px; bottom: 12px;
  padding: 6px 16px; background: #3370ff; color: #fff;
  border: none; border-radius: 4px; cursor: pointer; font-size: 13px; transition: all 0.3s;
}
.comment-submit:hover { background: #0052d9; }
</style>
