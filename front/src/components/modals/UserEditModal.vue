<template>
  <div v-if="visible" class="modal-overlay" @click.self="close">
    <div class="modal-box">
      <h3>{{ isEdit ? '编辑员工' : '添加员工' }}</h3>
      <div class="form-row">
        <label>显示名</label>
        <input v-model="form.displayName" class="form-input" placeholder="请输入显示名" />
      </div>
      <div class="form-row" v-if="!isEdit">
        <label>用户名</label>
        <input v-model="form.username" class="form-input" placeholder="请输入用户名" />
      </div>
      <div class="form-row" v-if="!isEdit">
        <label>密码</label>
        <input v-model="form.password" type="password" class="form-input" placeholder="请输入密码" />
      </div>
      <div class="form-row">
        <label>角色/职位</label>
        <input v-model="form.role" class="form-input" placeholder="如：前端工程师" />
      </div>
      <div class="form-row">
        <label>所属部门</label>
        <select v-model="form.deptId" class="form-input">
          <option :value="null">未分配</option>
          <option v-for="d in departments" :key="d.id" :value="d.id">{{ d.name }}</option>
        </select>
      </div>
      <div class="form-row">
        <label>上级</label>
        <select v-model="form.superiorId" class="form-input">
          <option :value="null">无</option>
          <option v-for="u in otherUsers" :key="u.id" :value="u.id">{{ u.displayName }} - {{ u.role }}</option>
        </select>
      </div>
      <div class="form-row">
        <label>头像字</label>
        <input v-model="form.avatar" class="form-input" maxlength="1" placeholder="姓氏单字" />
      </div>
      <div class="form-row">
        <label>颜色</label>
        <input v-model="form.color" type="color" class="form-input-color" />
      </div>
      <div class="modal-actions">
        <button class="btn-cancel" @click="close">取消</button>
        <button class="btn-primary" @click="handleSubmit">{{ isEdit ? '保存' : '创建' }}</button>
      </div>
    </div>
  </div>
</template>

<script>
import { createUser, updateUser } from '@/api/user'

export default {
  name: 'UserEditModal',
  props: {
    visible: Boolean,
    user: Object,          // 传入则为编辑模式，null 为新建
    departments: Array,
    allUsers: Array
  },
  data() {
    return {
      form: {
        username: '',
        password: '',
        displayName: '',
        role: '',
        deptId: null,
        superiorId: null,
        avatar: '',
        color: '#3370ff'
      }
    }
  },
  computed: {
    isEdit() {
      return this.user && this.user.id
    },
    otherUsers() {
      if (!this.allUsers) return []
      return this.allUsers.filter(u => !this.user || u.id !== this.user.id)
    }
  },
  watch: {
    user: {
      immediate: true,
      handler(val) {
        if (val && val.id) {
          this.form = {
            username: val.username || '',
            password: '',
            displayName: val.displayName || '',
            role: val.role || '',
            deptId: val.deptId || null,
            superiorId: val.superiorId || null,
            avatar: val.avatar || '',
            color: val.color || '#3370ff'
          }
        } else {
          this.form = {
            username: '', password: '', displayName: '', role: '',
            deptId: null, superiorId: null, avatar: '', color: '#3370ff'
          }
        }
      }
    }
  },
  methods: {
    close() {
      this.$emit('close')
    },
    async handleSubmit() {
      if (!this.form.displayName) return alert('请输入显示名')
      try {
        if (this.isEdit) {
          await updateUser(this.user.id, {
            displayName: this.form.displayName,
            role: this.form.role,
            deptId: this.form.deptId,
            superiorId: this.form.superiorId,
            avatar: this.form.avatar,
            color: this.form.color
          })
        } else {
          if (!this.form.username || !this.form.password) return alert('请输入用户名和密码')
          await createUser({
            username: this.form.username,
            password: this.form.password,
            displayName: this.form.displayName,
            role: this.form.role,
            deptId: this.form.deptId,
            superiorId: this.form.superiorId,
            avatar: this.form.avatar,
            color: this.form.color
          })
        }
        this.$emit('saved')
        this.close()
      } catch (e) {
        alert(e.message || '操作失败')
      }
    }
  }
}
</script>

<style scoped>
.modal-overlay {
  position: fixed; top: 0; left: 0; width: 100vw; height: 100vh;
  background: rgba(0,0,0,0.4); display: flex; align-items: center; justify-content: center; z-index: 1000;
}
.modal-box {
  background: #fff; border-radius: 12px; padding: 24px; width: 480px; max-width: 90vw;
  max-height: 80vh; overflow-y: auto;
}
.modal-box h3 { font-size: 18px; margin: 0 0 20px; }
.form-row { margin-bottom: 14px; }
.form-row label { display: block; font-size: 13px; color: #666; margin-bottom: 6px; font-weight: 500; }
.form-input {
  width: 100%; padding: 8px 12px; border: 1px solid #e5e7eb; border-radius: 6px;
  font-size: 14px; outline: none; box-sizing: border-box;
}
.form-input:focus { border-color: #3370ff; box-shadow: 0 0 0 2px rgba(51,112,255,0.1); }
.form-input-color { width: 60px; height: 36px; padding: 2px; cursor: pointer; }
.modal-actions { display: flex; gap: 12px; justify-content: flex-end; margin-top: 20px; }
.btn-primary {
  background: #3370ff; color: #fff; border: none; border-radius: 6px;
  padding: 8px 16px; font-size: 14px; cursor: pointer;
}
.btn-primary:hover { background: #2860e0; }
.btn-cancel {
  background: #fff; color: #333; border: 1px solid #d9d9d9; border-radius: 6px;
  padding: 8px 16px; font-size: 14px; cursor: pointer;
}
</style>
