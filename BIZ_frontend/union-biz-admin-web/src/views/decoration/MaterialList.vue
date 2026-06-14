<template>
  <div class="page-container">
    <SearchCard :model="searchForm" :loading="loading" @search="fetchList" @reset="handleReset">
      <el-form-item label="素材名称">
        <el-input v-model="searchForm.name" placeholder="请输入素材名称" clearable />
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="searchForm.type" placeholder="全部" clearable>
          <el-option label="图片" value="image" />
          <el-option label="视频" value="video" />
          <el-option label="其他" value="other" />
        </el-select>
      </el-form-item>
    </SearchCard>

    <TableCard>
      <template #title>素材列表</template>
      <template #actions>
        <el-button type="primary" @click="handleAdd">上传素材</el-button>
        <el-button type="danger" :disabled="!selectedIds.length" @click="handleBatchDel">批量删除</el-button>
      </template>

      <el-table v-loading="loading" :data="list" border stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column label="预览" width="100" align="center">
          <template #default="{ row }">
            <el-image
              v-if="row.type === 'image'"
              :src="row.fileUrl"
              style="width:60px;height:60px;border-radius:4px;"
              fit="cover"
              :preview-src-list="[row.fileUrl]"
            />
            <el-icon v-else :size="32" color="#909399"><VideoPlay /></el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="素材名称" min-width="160" show-overflow-tooltip />
        <el-table-column label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.type === 'image' ? 'primary' : 'warning'" size="small">
              {{ row.type === 'image' ? '图片' : row.type === 'video' ? '视频' : '其他' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="fileUrl" label="文件地址" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="danger" link size="small" @click="handleDel(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <template #pagination>
        <PaginationBar v-model:pageNum="searchForm.pageNum" v-model:pageSize="searchForm.pageSize" :total="total" @change="fetchList" />
      </template>
    </TableCard>

    <el-dialog v-model="dlgVisible" title="上传素材" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="素材名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入素材名称" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio value="image">图片</el-radio>
            <el-radio value="video">视频</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="文件URL" prop="fileUrl">
          <el-input v-model="form.fileUrl" placeholder="请输入文件URL或上传" />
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
import { VideoPlay } from '@element-plus/icons-vue'
import request from '@/utils/request'
import SearchCard from '@/components/SearchCard.vue'
import TableCard from '@/components/TableCard.vue'
import PaginationBar from '@/components/PaginationBar.vue'

const api = {
  list: (p) => request({ url: '/material/list', method: 'get', params: p }),
  create: (d) => request({ url: '/material', method: 'post', data: d }),
  del: (id) => request({ url: '/material/' + id, method: 'delete' }),
  batchDel: (ids) => request({ url: '/material/batch', method: 'delete', data: ids })
}

const loading = ref(false)
const submitting = ref(false)
const list = ref([])
const total = ref(0)
const dlgVisible = ref(false)
const formRef = ref(null)
const selectedIds = ref([])

const searchForm = reactive({ name: '', type: '', pageNum: 1, pageSize: 10 })
const form = reactive({ name: '', type: 'image', fileUrl: '' })
const rules = {
  name: [{ required: true, message: '请输入素材名称', trigger: 'blur' }],
  fileUrl: [{ required: true, message: '请输入文件URL', trigger: 'blur' }]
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
  Object.assign(searchForm, { name: '', type: '', pageNum: 1 })
  fetchList()
}

function handleSelectionChange(rows) {
  selectedIds.value = rows.map(r => r.id)
}

function handleAdd() {
  Object.assign(form, { name: '', type: 'image', fileUrl: '' })
  dlgVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      await api.create(form)
      ElMessage.success('上传成功')
      dlgVisible.value = false
      fetchList()
    } catch {} finally { submitting.value = false }
  })
}

function handleDel(row) {
  ElMessageBox.confirm('确定删除该素材？', '提示', { type: 'warning' }).then(async () => {
    try { await api.del(row.id); ElMessage.success('删除成功'); fetchList() } catch {}
  })
}

function handleBatchDel() {
  ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 个素材？`, '提示', { type: 'warning' }).then(async () => {
    try { await api.batchDel(selectedIds.value); ElMessage.success('批量删除成功'); fetchList() } catch {}
  })
}

onMounted(fetchList)
onActivated(fetchList)
</script>
