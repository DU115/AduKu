<template>
  <div class="page-container">
    <SearchCard :model="searchForm" :loading="loading" @search="fetchList" @reset="handleReset">
      <el-form-item label="公司名称">
        <el-input v-model="searchForm.name" placeholder="请输入公司名称" clearable />
      </el-form-item>
    </SearchCard>

    <TableCard>
      <template #title>物流公司列表</template>
      <template #actions>
        <el-button type="primary" @click="handleAdd">新增物流公司</el-button>
      </template>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="name" label="公司名称" min-width="160" />
        <el-table-column prop="code" label="公司编码" min-width="120" />
        <el-table-column label="Logo" width="80" align="center">
          <template #default="{ row }">
            <el-image v-if="row.icon" :src="row.icon" style="width:32px;height:32px;" fit="contain" />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" align="center" />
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

    <el-dialog v-model="dlgVisible" :title="editId ? '编辑物流公司' : '新增物流公司'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="公司名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入公司名称" />
        </el-form-item>
        <el-form-item label="公司编码" prop="code">
          <el-input v-model="form.code" placeholder="如：SF, YTO, ZTO" />
        </el-form-item>
        <el-form-item label="Logo URL">
          <el-input v-model="form.icon" placeholder="请输入Logo地址" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="9999" />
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
import request from '@/utils/request'
import SearchCard from '@/components/SearchCard.vue'
import TableCard from '@/components/TableCard.vue'
import PaginationBar from '@/components/PaginationBar.vue'

const api = {
  list: (p) => request({ url: '/maintenance/express/list', method: 'get', params: p }),
  create: (d) => request({ url: '/maintenance/express', method: 'post', data: d }),
  update: (id, d) => request({ url: '/maintenance/express/' + id, method: 'put', data: d }),
  del: (id) => request({ url: '/maintenance/express/' + id, method: 'delete' })
}

const loading = ref(false)
const submitting = ref(false)
const list = ref([])
const total = ref(0)
const dlgVisible = ref(false)
const editId = ref(null)
const formRef = ref(null)

const searchForm = reactive({ name: '', pageNum: 1, pageSize: 10 })
const form = reactive({ name: '', code: '', icon: '', sort: 0, status: 1 })
const rules = {
  name: [{ required: true, message: '请输入公司名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入公司编码', trigger: 'blur' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await api.list(searchForm)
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
  Object.assign(form, { name: '', code: '', icon: '', sort: 0, status: 1 })
  dlgVisible.value = true
}

function handleEdit(row) {
  editId.value = row.id
  Object.assign(form, { name: row.name, code: row.code, icon: row.icon || '', sort: row.sort || 0, status: row.status })
  dlgVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      if (editId.value) { await api.update(editId.value, form); ElMessage.success('更新成功') }
      else { await api.create(form); ElMessage.success('新增成功') }
      dlgVisible.value = false
      fetchList()
    } catch {} finally { submitting.value = false }
  })
}

function handleDel(row) {
  ElMessageBox.confirm('确定删除该物流公司？', '提示', { type: 'warning' }).then(async () => {
    try { await api.del(row.id); ElMessage.success('删除成功'); fetchList() } catch {}
  })
}

onMounted(fetchList)
onActivated(fetchList)
</script>
