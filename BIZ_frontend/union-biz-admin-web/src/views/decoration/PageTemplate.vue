<template>
  <div class="page-container">
    <SearchCard :model="searchForm" :loading="loading" @search="fetchList" @reset="handleReset">
      <el-form-item label="模板名称">
        <el-input v-model="searchForm.name" placeholder="请输入模板名称" clearable />
      </el-form-item>
    </SearchCard>

    <TableCard>
      <template #title>页面模板列表</template>
      <template #actions>
        <el-button type="primary" @click="handleAdd">新增模板</el-button>
      </template>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="name" label="模板名称" min-width="160" />
        <el-table-column label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small">{{ row.type === 'home' ? '首页' : row.type === 'category' ? '分类' : row.type || '其他' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '已发布' : '未发布' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              link size="small"
              @click="handleToggleStatus(row)"
            >{{ row.status === 1 ? '取消发布' : '发布' }}</el-button>
            <el-button type="danger" link size="small" @click="handleDel(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <template #pagination>
        <PaginationBar v-model:pageNum="searchForm.pageNum" v-model:pageSize="searchForm.pageSize" :total="total" @change="fetchList" />
      </template>
    </TableCard>

    <el-dialog v-model="dlgVisible" :title="editId ? '编辑模板' : '新增模板'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="模板名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入模板名称" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择类型">
            <el-option label="首页" value="home" />
            <el-option label="分类" value="category" />
            <el-option label="自定义" value="custom" />
          </el-select>
        </el-form-item>
        <el-form-item label="模板内容">
          <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入JSON格式的模板内容" />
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
  list: (p) => request({ url: '/page-template/list', method: 'get', params: p }),
  create: (d) => request({ url: '/page-template', method: 'post', data: d }),
  update: (id, d) => request({ url: '/page-template/' + id, method: 'put', data: d }),
  del: (id) => request({ url: '/page-template/' + id, method: 'delete' }),
  publish: (id) => request({ url: '/page-template/' + id + '/publish', method: 'put' }),
  unpublish: (id) => request({ url: '/page-template/' + id + '/unpublish', method: 'put' })
}

const loading = ref(false)
const submitting = ref(false)
const list = ref([])
const total = ref(0)
const dlgVisible = ref(false)
const editId = ref(null)
const formRef = ref(null)

const searchForm = reactive({ name: '', pageNum: 1, pageSize: 10 })
const form = reactive({ name: '', type: 'home', content: '' })
const rules = {
  name: [{ required: true, message: '请输入模板名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }]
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
  Object.assign(form, { name: '', type: 'home', content: '' })
  dlgVisible.value = true
}

function handleEdit(row) {
  editId.value = row.id
  Object.assign(form, { name: row.name, type: row.type || 'home', content: row.content || '' })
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

async function handleToggleStatus(row) {
  try {
    if (row.status === 1) {
      await api.unpublish(row.id)
      ElMessage.success('已取消发布')
    } else {
      await api.publish(row.id)
      ElMessage.success('已发布')
    }
    fetchList()
  } catch {}
}

function handleDel(row) {
  ElMessageBox.confirm('确定删除该模板？', '提示', { type: 'warning' }).then(async () => {
    try { await api.del(row.id); ElMessage.success('删除成功'); fetchList() } catch {}
  })
}

onMounted(fetchList)
onActivated(fetchList)
</script>
