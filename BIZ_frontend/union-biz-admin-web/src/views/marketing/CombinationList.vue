<template>
  <div class="page-container">
    <SearchCard :model="searchForm" :loading="loading" @search="fetchList" @reset="handleReset">
      <el-form-item label="活动名称">
        <el-input v-model="searchForm.name" placeholder="请输入活动名称" clearable />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="全部" clearable>
          <el-option v-for="item in ACTIVITY_STATUS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
    </SearchCard>

    <TableCard>
      <template #title>拼团活动列表</template>
      <template #actions>
        <el-button type="primary" @click="handleAdd">新增拼团</el-button>
      </template>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="name" label="活动名称" min-width="160" show-overflow-tooltip />
        <el-table-column label="拼团价" width="100" align="center">
          <template #default="{ row }">
            <span class="text-danger">¥{{ row.combinationPrice || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="成团人数" width="100" align="center">
          <template #default="{ row }">{{ row.combinationCount || 0 }}人</template>
        </el-table-column>
        <el-table-column label="活动时间" min-width="200">
          <template #default="{ row }">
            <div>{{ formatDate(row.startTime) }}</div>
            <div style="color:#909399;font-size:12px;">至 {{ formatDate(row.endTime) }}</div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(ACTIVITY_STATUS, row.status)" size="small">
              {{ statusMap(ACTIVITY_STATUS, row.status) }}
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

    <el-dialog v-model="dlgVisible" :title="editId ? '编辑拼团' : '新增拼团'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="活动名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入活动名称" />
        </el-form-item>
        <el-form-item label="拼团价" prop="combinationPrice">
          <el-input-number v-model="form.combinationPrice" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="成团人数" prop="combinationCount">
          <el-input-number v-model="form.combinationCount" :min="2" :max="100" />
        </el-form-item>
        <el-form-item label="活动时间" prop="timeRange">
          <el-date-picker v-model="form.timeRange" type="datetimerange" range-separator="至" start-placeholder="开始时间" end-placeholder="结束时间" value-format="YYYY-MM-DD HH:mm:ss" />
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
import { getCombinationList, createCombination, updateCombination, deleteCombination, getCombinationById } from '@/api/marketing'
import { formatDate, statusMap, statusType } from '@/utils/format'
import { ACTIVITY_STATUS } from '@/utils/constants'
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

const searchForm = reactive({ name: '', status: '', pageNum: 1, pageSize: 10 })
const form = reactive({ name: '', combinationPrice: 0, combinationCount: 2, timeRange: [], sort: 0, status: 1 })
const rules = {
  name: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  combinationPrice: [{ required: true, message: '请输入拼团价', trigger: 'blur' }],
  combinationCount: [{ required: true, message: '请输入成团人数', trigger: 'blur' }],
  timeRange: [{ required: true, message: '请选择活动时间', trigger: 'change' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getCombinationList(searchForm)
    list.value = res.data?.records || res.data || []
    total.value = Number(res.data?.total) || list.value.length
  } catch {} finally { loading.value = false }
}

function handleReset() {
  Object.assign(searchForm, { name: '', status: '', pageNum: 1 })
  fetchList()
}

function handleAdd() {
  editId.value = null
  Object.assign(form, { name: '', combinationPrice: 0, combinationCount: 2, timeRange: [], sort: 0, status: 1 })
  dlgVisible.value = true
}

async function handleEdit(row) {
  editId.value = row.id
  try {
    const res = await getCombinationById(row.id)
    const d = res.data || row
    Object.assign(form, { name: d.name, combinationPrice: d.combinationPrice, combinationCount: d.combinationCount, timeRange: [d.startTime, d.endTime], sort: d.sort || 0, status: d.status })
  } catch {
    Object.assign(form, { name: row.name, combinationPrice: row.combinationPrice, combinationCount: row.combinationCount, timeRange: [row.startTime, row.endTime], sort: row.sort || 0, status: row.status })
  }
  dlgVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const data = { name: form.name, combinationPrice: form.combinationPrice, combinationCount: form.combinationCount, startTime: form.timeRange[0], endTime: form.timeRange[1], sort: form.sort, status: form.status }
      if (editId.value) { await updateCombination(editId.value, data); ElMessage.success('更新成功') }
      else { await createCombination(data); ElMessage.success('新增成功') }
      dlgVisible.value = false
      fetchList()
    } catch {} finally { submitting.value = false }
  })
}

function handleDel(row) {
  ElMessageBox.confirm('确定删除该拼团活动？', '提示', { type: 'warning' }).then(async () => {
    try { await deleteCombination(row.id); ElMessage.success('删除成功'); fetchList() } catch {}
  })
}

onMounted(fetchList)
onActivated(fetchList)
</script>