<template>
  <div class="page-container">
    <SearchCard :model="searchForm" :loading="loading" @search="fetchList" @reset="handleReset">
      <el-form-item label="提货点名称">
        <el-input v-model="searchForm.name" placeholder="请输入名称" clearable />
      </el-form-item>
    </SearchCard>

    <TableCard>
      <template #title>提货点列表</template>
      <template #actions>
        <el-button type="primary" @click="handleAdd">新增提货点</el-button>
      </template>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="name" label="名称" min-width="140" />
        <el-table-column prop="address" label="地址" min-width="200" show-overflow-tooltip />
        <el-table-column prop="phone" label="联系电话" width="140" />
        <el-table-column prop="longitude" label="经度" width="100" align="center" />
        <el-table-column prop="latitude" label="纬度" width="100" align="center" />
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

    <el-dialog v-model="dlgVisible" :title="editId ? '编辑提货点' : '新增提货点'" width="550px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入提货点名称" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="经度">
          <el-input-number v-model="form.longitude" :min="0" :max="180" :precision="6" style="width:100%;" />
        </el-form-item>
        <el-form-item label="纬度">
          <el-input-number v-model="form.latitude" :min="0" :max="90" :precision="6" style="width:100%;" />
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
import { ref, reactive, onMounted,onActivated } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPickupPointList, createPickupPoint, updatePickupPoint, deletePickupPoint, getPickupPointById } from '@/api/system'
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

const searchForm = reactive({ name: '', pageNum: 1, pageSize: 10 })
const form = reactive({ name: '', address: '', phone: '', longitude: 0, latitude: 0, status: 1 })
const rules = {
  name: [{ required: true, message: '请输入提货点名称', trigger: 'blur' }],
  address: [{ required: true, message: '请输入地址', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getPickupPointList(searchForm)
    list.value = res.data?.records || res.data || []
    total.value = Number(res.data?.total) || list.value.length
  } catch {} finally { loading.value = false }
}

function handleReset() {
  Object.assign(searchForm, { name: '', pageNum: 1 })
  fetchList()
}

function handleAdd() {
  editId.value = null
  Object.assign(form, { name: '', address: '', phone: '', longitude: 0, latitude: 0, status: 1 })
  dlgVisible.value = true
}

async function handleEdit(row) {
  editId.value = row.id
  try {
    const res = await getPickupPointById(row.id)
    const d = res.data || row
    Object.assign(form, { name: d.name, address: d.address, phone: d.phone, longitude: d.longitude || 0, latitude: d.latitude || 0, status: d.status })
  } catch {
    Object.assign(form, { name: row.name, address: row.address, phone: row.phone, longitude: row.longitude || 0, latitude: row.latitude || 0, status: row.status })
  }
  dlgVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      if (editId.value) { await updatePickupPoint(editId.value, form); ElMessage.success('更新成功') }
      else { await createPickupPoint(form); ElMessage.success('新增成功') }
      dlgVisible.value = false
      fetchList()
    } catch {} finally { submitting.value = false }
  })
}

function handleDel(row) {
  ElMessageBox.confirm('确定删除该提货点？', '提示', { type: 'warning' }).then(async () => {
    try { await deletePickupPoint(row.id); ElMessage.success('删除成功'); fetchList() } catch {}
  })
}

onMounted(fetchList)
onActivated(fetchList)
</script>
