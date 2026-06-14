<template>
  <div class="page-container">
    <SearchCard :model="searchForm" :loading="loading" @search="fetchList" @reset="handleReset">
      <el-form-item label="核销员名称">
        <el-input v-model="searchForm.name" placeholder="请输入名称" clearable />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable />
      </el-form-item>
    </SearchCard>

    <TableCard>
      <template #title>核销员列表</template>
      <template #actions>
        <el-button type="primary" @click="handleAdd">新增核销员</el-button>
      </template>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="name" label="姓名" min-width="120" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column label="关联提货点" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ row.pickupPointName || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDel(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <template #pagination>
        <PaginationBar v-model:pageNum="searchForm.pageNum" v-model:pageSize="searchForm.pageSize" :total="total" @change="fetchList" />
      </template>
    </TableCard>

    <el-dialog v-model="dlgVisible" :title="editId ? '编辑核销员' : '新增核销员'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入核销员姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="关联提货点">
          <el-select v-model="form.pickupPointId" placeholder="请选择提货点" clearable>
            <el-option v-for="p in pickupPoints" :key="p.id" :label="p.name" :value="p.id" />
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
import { getVerifierList, createVerifier, updateVerifier, deleteVerifier, getVerifierById, getPickupPointList } from '@/api/system'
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
const pickupPoints = ref([])

const searchForm = reactive({ name: '', phone: '', pageNum: 1, pageSize: 10 })
const form = reactive({ name: '', phone: '', pickupPointId: '', status: 1 })
const rules = {
  name: [{ required: true, message: '请输入核销员姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, { pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getVerifierList(searchForm)
    list.value = res.data?.records || res.data || []
    total.value = Number(res.data?.total) || list.value.length
  } catch {} finally { loading.value = false }
}

async function fetchPickupPoints() {
  try {
    const res = await getPickupPointList({ pageSize: 100 })
    pickupPoints.value = res.data?.records || res.data || []
  } catch {}
}

function handleReset() {
  Object.assign(searchForm, { name: '', phone: '', pageNum: 1 })
  fetchList()
}

function handleAdd() {
  editId.value = null
  Object.assign(form, { name: '', phone: '', pickupPointId: '', status: 1 })
  dlgVisible.value = true
}

async function handleEdit(row) {
  editId.value = row.id
  try {
    const res = await getVerifierById(row.id)
    const d = res.data || row
    Object.assign(form, { name: d.name, phone: d.phone, pickupPointId: d.pickupPointId || '', status: d.status })
  } catch {
    Object.assign(form, { name: row.name, phone: row.phone, pickupPointId: row.pickupPointId || '', status: row.status })
  }
  dlgVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      if (editId.value) { await updateVerifier(editId.value, form); ElMessage.success('更新成功') }
      else { await createVerifier(form); ElMessage.success('新增成功') }
      dlgVisible.value = false
      fetchList()
    } catch {} finally { submitting.value = false }
  })
}

function handleDel(row) {
  ElMessageBox.confirm('确定删除该核销员？', '提示', { type: 'warning' }).then(async () => {
    try { await deleteVerifier(row.id); ElMessage.success('删除成功'); fetchList() } catch {}
  })
}

onMounted(() => {
  fetchList()
  fetchPickupPoints()
})

onActivated(() => {
  fetchList()
})
</script>
