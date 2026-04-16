<template>
  <div class="dept-manage-view">
    <div class="dept-manage-header">
      <h2>部门管理</h2>
      <button class="btn-primary" @click="showAddDept(null)">+ 添加顶级部门</button>
    </div>
    <div class="dept-manage-body">
      <!-- 左侧：部门树 -->
      <div class="dept-tree-panel">
        <div v-if="treeData && treeData.children && treeData.children.length" class="dept-tree">
          <dept-node
            v-for="dept in treeData.children"
            :key="dept.id"
            :node="dept"
            :selected-id="selectedDeptId"
            @select="selectDept"
            @add-child="showAddDept"
          />
        </div>
        <div v-else class="empty-tip">暂无部门数据</div>
      </div>
      <!-- 右侧：部门详情/编辑 -->
      <div class="dept-detail-panel">
        <template v-if="selectedDept">
          <div class="detail-header">
            <h3>{{ selectedDept.name }}</h3>
            <button class="btn-danger" @click="handleDelete">删除部门</button>
          </div>
          <div class="detail-form">
            <div class="form-row">
              <label>部门名称</label>
              <input v-model="editForm.name" class="form-input" />
            </div>
            <div class="form-row">
              <label>上级部门</label>
              <select v-model="editForm.parentId" class="form-input">
                <option :value="null">无（顶级部门）</option>
                <option v-for="d in flatDepartments.filter(d => d.id !== selectedDeptId)" :key="d.id" :value="d.id">{{ d.name }}</option>
              </select>
            </div>
            <div class="form-row">
              <label>部门负责人</label>
              <select v-model="editForm.leaderId" class="form-input">
                <option :value="null">未指定</option>
                <option v-for="u in deptUsers" :key="u.id" :value="u.id">{{ u.displayName }} - {{ u.role }}</option>
              </select>
            </div>
            <div class="form-row">
              <label>排序</label>
              <input v-model.number="editForm.sortOrder" type="number" class="form-input" />
            </div>
            <div class="form-row">
              <label>部门员工 ({{ deptUsers.length }})</label>
              <div class="dept-user-list">
                <div v-for="u in deptUsers" :key="u.id" class="dept-user-item">
                  <div class="user-avatar-small" :style="{ background: u.color }">{{ u.avatar }}</div>
                  <span class="dept-user-name">{{ u.displayName }}</span>
                  <span class="dept-user-role">{{ u.role }}</span>
                  <button class="dept-user-edit" @click="editUser(u)">编辑</button>
                  <button class="dept-user-remove" @click="removeUser(u)">移除</button>
                </div>
                <div v-if="!deptUsers.length" class="empty-tip">该部门暂无员工</div>
                <button class="btn-add-user" @click="openAddUserModal">+ 添加员工</button>
              </div>
            </div>
            <button class="btn-primary" @click="handleSave">保存修改</button>
          </div>
        </template>
        <template v-else>
          <div class="empty-tip">请在左侧选择一个部门</div>
        </template>
      </div>
    </div>

    <!-- 新增部门弹窗 -->
    <div v-if="showAddModal" class="modal-overlay" @click.self="showAddModal = false">
      <div class="modal-box">
        <h3>添加{{ addChildTo ? '子' : '' }}部门</h3>
        <div class="form-row">
          <label>部门名称</label>
          <input v-model="addForm.name" class="form-input" placeholder="请输入部门名称" />
        </div>
        <div class="form-row" v-if="addChildTo">
          <label>上级部门</label>
          <input :value="addChildTo.name" class="form-input" disabled />
        </div>
        <div class="form-row">
          <label>负责人</label>
          <select v-model="addForm.leaderId" class="form-input">
            <option :value="null">未指定</option>
            <option v-for="u in allUsers" :key="u.id" :value="u.id">{{ u.displayName }} - {{ u.role }}</option>
          </select>
        </div>
        <div class="form-row">
          <label>排序</label>
          <input v-model.number="addForm.sortOrder" type="number" class="form-input" />
        </div>
        <div class="modal-actions">
          <button class="btn-cancel" @click="showAddModal = false">取消</button>
          <button class="btn-primary" @click="handleAdd">确认添加</button>
        </div>
      </div>
    </div>

    <!-- 用户编辑弹窗 -->
    <user-edit-modal
      :visible="showUserModal"
      :user="editingUser"
      :departments="departments"
      :all-users="allUsers"
      @close="showUserModal = false"
      @saved="onUserSaved"
    />

    <!-- 添加员工弹窗 -->
    <div v-if="showAddUserModal" class="modal-overlay" @click.self="showAddUserModal = false">
      <div class="modal-box add-user-modal">
        <h3>添加员工到「{{ selectedDept.name }}」</h3>
        <div class="add-user-search">
          <input v-model="addUserKeyword" class="form-input" placeholder="搜索姓名或用户名" @input="debouncedSearchUsers" />
        </div>
        <div class="add-user-list">
          <div v-for="u in addUserList" :key="u.id" class="add-user-item"
               :class="{ selected: addUserIds.includes(u.id) }" @click="toggleAddUser(u.id)">
            <div class="user-avatar-small" :style="{ background: u.color }">{{ u.avatar }}</div>
            <span class="dept-user-name">{{ u.displayName }}</span>
            <span class="dept-user-username">{{ u.username }}</span>
            <span class="dept-user-role">{{ u.role }}</span>
            <span class="add-user-check">{{ addUserIds.includes(u.id) ? '✓' : '' }}</span>
          </div>
          <div v-if="!addUserList.length" class="empty-tip">没有可添加的员工</div>
        </div>
        <div class="add-user-pagination" v-if="addUserTotal > addUserPageSize">
          <button class="btn-page" :disabled="addUserPageNum <= 1" @click="addUserPageNum--; loadUndepartedUsers()">上一页</button>
          <span class="page-info">{{ addUserPageNum }} / {{ addUserTotalPages }}</span>
          <button class="btn-page" :disabled="addUserPageNum >= addUserTotalPages" @click="addUserPageNum++; loadUndepartedUsers()">下一页</button>
        </div>
        <div class="modal-actions">
          <button class="btn-cancel" @click="showAddUserModal = false">取消</button>
          <button class="btn-primary" @click="handleAddUsers">确认添加 ({{ addUserIds.length }})</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import { createDepartment, updateDepartment, deleteDepartment } from '@/api/department'
import { updateUser, getUndepartedUsers } from '@/api/user'
import UserEditModal from '@/components/modals/UserEditModal.vue'
import DeptNode from '@/components/DeptNode.vue'

export default {
  name: 'DepartmentManageView',
  components: { DeptNode, UserEditModal },
  data() {
    return {
      selectedDeptId: null,
      editForm: { name: '', parentId: null, leaderId: null, sortOrder: 0 },
      showAddModal: false,
      addChildTo: null,
      addForm: { name: '', leaderId: null, sortOrder: 0 },
      showUserModal: false,
      editingUser: null,
      showAddUserModal: false,
      addUserIds: [],
      addUserKeyword: '',
      addUserList: [],
      addUserPageNum: 1,
      addUserPageSize: 10,
      addUserTotal: 0,
      searchTimer: null
    }
  },
  computed: {
    ...mapGetters('auth', ['currentUser']),
    ...mapGetters('user', ['allUsers']),
    ...mapGetters('department', ['departments', 'departmentTree']),
    flatDepartments() { return this.departments },
    treeData() { return this.departmentTree },
    selectedDept() {
      if (!this.selectedDeptId) return null
      return this.departments.find(d => d.id === this.selectedDeptId)
    },
    deptUsers() {
      if (!this.selectedDeptId) return []
      return this.allUsers.filter(u => u.deptId === this.selectedDeptId)
    },
    addUserTotalPages() {
      return Math.ceil(this.addUserTotal / this.addUserPageSize)
    }
  },
  watch: {
    selectedDeptId(val) {
      const dept = this.departments.find(d => d.id === val)
      if (dept) {
        this.editForm = {
          name: dept.name,
          parentId: dept.parentId,
          leaderId: dept.leaderId,
          sortOrder: dept.sortOrder || 0
        }
      }
    }
  },
  methods: {
    selectDept(deptId) {
      this.selectedDeptId = deptId
    },
    showAddDept(parent) {
      this.addChildTo = parent
      this.addForm = { name: '', leaderId: null, sortOrder: 0 }
      this.showAddModal = true
    },
    async handleAdd() {
      if (!this.addForm.name) return alert('请输入部门名称')
      try {
        await createDepartment({
          name: this.addForm.name,
          parentId: this.addChildTo ? this.addChildTo.id : null,
          leaderId: this.addForm.leaderId,
          sortOrder: this.addForm.sortOrder || 0
        })
        this.showAddModal = false
        this.reloadDepartments()
      } catch (e) {
        alert(e.message || '创建失败')
      }
    },
    async handleSave() {
      if (!this.selectedDeptId) return
      try {
        await updateDepartment(this.selectedDeptId, {
          name: this.editForm.name,
          parentId: this.editForm.parentId,
          leaderId: this.editForm.leaderId,
          sortOrder: this.editForm.sortOrder
        })
        alert('保存成功')
        this.reloadDepartments()
      } catch (e) {
        alert(e.message || '保存失败')
      }
    },
    async handleDelete() {
      if (!this.selectedDeptId) return
      if (!confirm('确认删除该部门？')) return
      try {
        await deleteDepartment(this.selectedDeptId)
        this.selectedDeptId = null
        this.reloadDepartments()
      } catch (e) {
        alert(e.message || '删除失败')
      }
    },
    async reloadDepartments() {
      await this.$store.dispatch('department/loadDepartments')
      await this.$store.dispatch('department/loadDepartmentTree')
      await this.$store.dispatch('user/loadUsers')
    },
    editUser(user) {
      this.editingUser = user
      this.showUserModal = true
    },
    onUserSaved() {
      this.reloadDepartments()
    },
    async removeUser(user) {
      if (!confirm(`确认将「${user.displayName}」从该部门移除？`)) return
      try {
        await updateUser(user.id, { clearDeptId: true })
        this.reloadDepartments()
      } catch (e) {
        alert(e.message || '移除失败')
      }
    },
    openAddUserModal() {
      this.showAddUserModal = true
      this.addUserIds = []
      this.addUserKeyword = ''
      this.addUserPageNum = 1
      this.loadUndepartedUsers()
    },
    async loadUndepartedUsers() {
      try {
        const res = await getUndepartedUsers({
          pageNum: this.addUserPageNum,
          pageSize: this.addUserPageSize,
          keyword: this.addUserKeyword || undefined
        })
        this.addUserList = res.data.list
        this.addUserTotal = res.data.total
      } catch (e) {
        this.addUserList = []
        this.addUserTotal = 0
      }
    },
    debouncedSearchUsers() {
      clearTimeout(this.searchTimer)
      this.searchTimer = setTimeout(() => {
        this.addUserPageNum = 1
        this.loadUndepartedUsers()
      }, 300)
    },
    toggleAddUser(userId) {
      const idx = this.addUserIds.indexOf(userId)
      if (idx >= 0) {
        this.addUserIds.splice(idx, 1)
      } else {
        this.addUserIds.push(userId)
      }
    },
    async handleAddUsers() {
      if (!this.addUserIds.length) return
      try {
        await Promise.all(this.addUserIds.map(uid => updateUser(uid, { deptId: this.selectedDeptId })))
        this.showAddUserModal = false
        this.addUserIds = []
        this.reloadDepartments()
      } catch (e) {
        alert(e.message || '添加失败')
      }
    }
  },
  async mounted() {
    await this.$store.dispatch('department/loadDepartments')
    await this.$store.dispatch('department/loadDepartmentTree')
  }
}
</script>

<style scoped>
.dept-manage-view {
  max-width: 1200px;
  margin: 0 auto;
}
.dept-manage-header {
  display: flex; align-items: center; justify-content: space-between;
  margin-bottom: 24px;
}
.dept-manage-header h2 { font-size: 20px; font-weight: 600; margin: 0; }
.dept-manage-body {
  display: flex; gap: 24px; min-height: 600px;
}
.dept-tree-panel {
  width: 300px; background: #fff; border: 1px solid #e5e7eb; border-radius: 8px;
  padding: 16px; overflow-y: auto;
}
.dept-detail-panel {
  flex: 1; background: #fff; border: 1px solid #e5e7eb; border-radius: 8px;
  padding: 24px;
}
.detail-header {
  display: flex; align-items: center; justify-content: space-between;
  margin-bottom: 24px; padding-bottom: 16px; border-bottom: 1px solid #e5e7eb;
}
.detail-header h3 { font-size: 18px; margin: 0; }
.form-row {
  margin-bottom: 16px;
}
.form-row label {
  display: block; font-size: 13px; color: #666; margin-bottom: 6px; font-weight: 500;
}
.form-input {
  width: 100%; padding: 8px 12px; border: 1px solid #e5e7eb; border-radius: 6px;
  font-size: 14px; outline: none;
}
.form-input:focus { border-color: #3370ff; box-shadow: 0 0 0 2px rgba(51,112,255,0.1); }
.dept-user-list { max-height: 200px; overflow-y: auto; }
.dept-user-item {
  display: flex; align-items: center; gap: 8px;
  padding: 6px 8px; border-radius: 4px;
}
.dept-user-name { font-size: 14px; }
.dept-user-role { font-size: 12px; color: #999; }
.dept-user-edit {
  margin-left: auto; background: none; border: 1px solid #d9d9d9; border-radius: 4px;
  font-size: 12px; cursor: pointer; padding: 2px 8px; color: #666;
}
.dept-user-edit:hover { border-color: #3370ff; color: #3370ff; }
.dept-user-remove {
  background: none; border: 1px solid #d9d9d9; border-radius: 4px;
  font-size: 12px; cursor: pointer; padding: 2px 8px; color: #999;
}
.dept-user-remove:hover { border-color: #ff4d4f; color: #ff4d4f; }
.btn-add-user {
  margin-top: 8px; background: none; border: 1px dashed #d9d9d9; border-radius: 6px;
  padding: 8px; font-size: 13px; color: #3370ff; cursor: pointer; width: 100%;
  transition: all 0.2s;
}
.btn-add-user:hover { border-color: #3370ff; background: #f5f7fa; }

/* 添加员工弹窗 */
.add-user-modal { width: 520px; }
.add-user-search { margin-bottom: 12px; }
.add-user-list { max-height: 300px; overflow-y: auto; border: 1px solid #e5e7eb; border-radius: 6px; }
.add-user-item {
  display: flex; align-items: center; gap: 8px;
  padding: 8px 12px; cursor: pointer; transition: background 0.15s; font-size: 14px;
}
.add-user-item:hover { background: #f5f7fa; }
.add-user-item.selected { background: #e8f1ff; }
.dept-user-username { font-size: 12px; color: #666; }
.add-user-check { margin-left: auto; color: #3370ff; font-size: 14px; width: 16px; }
.add-user-pagination {
  display: flex; align-items: center; justify-content: center; gap: 12px;
  margin-top: 12px; font-size: 13px; color: #666;
}
.btn-page {
  background: #fff; border: 1px solid #d9d9d9; border-radius: 4px;
  padding: 4px 12px; font-size: 13px; cursor: pointer; color: #333;
}
.btn-page:hover:not(:disabled) { border-color: #3370ff; color: #3370ff; }
.btn-page:disabled { opacity: 0.4; cursor: not-allowed; }
.page-info { min-width: 60px; text-align: center; }
.user-avatar-small {
  width: 28px; height: 28px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-weight: 500; font-size: 12px; flex-shrink: 0;
}
.empty-tip { color: #999; font-size: 14px; padding: 20px; text-align: center; }

.btn-primary {
  background: #3370ff; color: #fff; border: none; border-radius: 6px;
  padding: 8px 16px; font-size: 14px; cursor: pointer; transition: background 0.2s;
}
.btn-primary:hover { background: #2860e0; }
.btn-danger {
  background: #ff4d4f; color: #fff; border: none; border-radius: 6px;
  padding: 8px 16px; font-size: 14px; cursor: pointer;
}
.btn-danger:hover { background: #e03e3f; }
.btn-cancel {
  background: #fff; color: #333; border: 1px solid #d9d9d9; border-radius: 6px;
  padding: 8px 16px; font-size: 14px; cursor: pointer;
}

.modal-overlay {
  position: fixed; top: 0; left: 0; width: 100vw; height: 100vh;
  background: rgba(0,0,0,0.4); display: flex; align-items: center; justify-content: center; z-index: 1000;
}
.modal-box {
  background: #fff; border-radius: 12px; padding: 24px; width: 480px; max-width: 90vw;
}
.modal-box h3 { font-size: 18px; margin: 0 0 20px; }
.modal-actions {
  display: flex; gap: 12px; justify-content: flex-end; margin-top: 20px;
}
</style>
