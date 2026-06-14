<template>
  <div class="page-container">
    <SearchCard :model="searchForm" :loading="loading" @search="fetchList" @reset="handleReset">
      <el-form-item label="用户名">
        <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="全部" clearable>
          <el-option v-for="item in STATUS_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
    </SearchCard>

    <TableCard>
      <template #title>管理员列表</template>
      <template #actions>
        <el-button type="primary" @click="handleAdd">新增管理员</el-button>
      </template>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column label="角色" min-width="120">
          <template #default="{ row }">
            <el-tag size="small">{{ row.roleName || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              :active-value="true"
              :inactive-value="false"
              @change="(val) => handleStatusChange(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginTime" label="最后登录" width="170" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link size="small" @click="handleResetPwd(row)">重置密码</el-button>
            <el-button type="danger" link size="small" @click="handleDel(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <template #pagination>
        <PaginationBar v-model:pageNum="searchForm.pageNum" v-model:pageSize="searchForm.pageSize" :total="total" @change="fetchList" />
      </template>
    </TableCard>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dlgVisible" :title="editId ? '编辑管理员' : '新增管理员'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="!!editId" />
        </el-form-item>
        <el-form-item v-if="!editId" label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" placeholder="请选择角色">
            <el-option v-for="role in roleList" :key="role.id" :label="role.name" :value="role.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dlgVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onActivated } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminList, createAdmin, updateAdmin, deleteAdmin, getAdminById, updateAdminStatus, resetPassword, getRoleList } from '@/api/system'
import { STATUS_OPTIONS } from '@/utils/constants'
import SearchCard from '@/components/SearchCard.vue'
import TableCard from '@/components/TableCard.vue'
import PaginationBar from '@/components/PaginationBar.vue'

const loading = ref(false)
const submitting = ref(false)
const list = ref([])
const total = ref(0)
const dlgVisible = ref(false)
const editId = ref(null)
const formRef = ref(null)
const roleList = ref([])

const searchForm = reactive({ username: '', status: '', pageNum: 1, pageSize: 10 })
const form = reactive({ username: '', password: '', nickname: '', roleId: '', status: 1 })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getAdminList(searchForm)
    list.value = res.data?.records || res.data || []
    total.value = Number(res.data?.total) || list.value.length
  } catch {} finally { loading.value = false }
}

async function fetchRoles() {
  try {
    const res = await getRoleList({ pageSize: 100 })
    roleList.value = res.data?.records || res.data || []
  } catch {}
}

function handleReset() {
  Object.assign(searchForm, { username: '', status: '', pageNum: 1 })
  fetchList()
}

function handleAdd() {
  editId.value = null
  Object.assign(form, { username: '', password: '', nickname: '', roleId: '', status: 1 })
  dlgVisible.value = true
}

async function handleEdit(row) {
  editId.value = row.id
  try {
    const res = await getAdminById(row.id)
    const d = res.data || row
    Object.assign(form, { username: d.username, nickname: d.nickname, roleId: d.roleId, status: d.status, password: '' })
  } catch {
    Object.assign(form, { username: row.username, nickname: row.nickname, roleId: row.roleId, status: row.status, password: '' })
  }
  dlgVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const data = { ...form }
      if (editId.value) {
        delete data.password
        await updateAdmin(editId.value, data)
        ElMessage.success('更新成功')
      } else {
        await createAdmin(data)
        ElMessage.success('新增成功')
      }
      dlgVisible.value = false
      fetchList()
    } catch {} finally { submitting.value = false }
  })
}

async function handleStatusChange(row, val) {
  try {
    await updateAdminStatus(row.id, val ? 1 : 0)
    ElMessage.success('状态更新成功')
    fetchList()
  } catch {}
}

function handleResetPwd(row) {
  ElMessageBox.prompt('请输入新密码', '重置密码', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /.{6,}/,
    inputErrorMessage: '密码至少6位'
  }).then(async ({ value }) => {
    try {
      await resetPassword(row.id, value)
      ElMessage.success('密码重置成功')
    } catch {}
  })
}

function handleDel(row) {
  ElMessageBox.confirm('确定删除该管理员？', '提示', { type: 'warning' }).then(async () => {
    try { await deleteAdmin(row.id); ElMessage.success('删除成功'); fetchList() } catch {}
  })
}

onMounted(() => {
  fetchList()
  fetchRoles()
})

onActivated(() => {
  fetchList()
})
</script>
