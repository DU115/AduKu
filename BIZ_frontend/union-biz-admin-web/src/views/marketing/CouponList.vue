<template>
  <div class="page-container">
    <SearchCard :model="searchForm" :loading="loading" @search="fetchList" @reset="handleReset">
      <el-form-item label="优惠券名称">
        <el-input v-model="searchForm.name" placeholder="请输入名称" clearable />
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="searchForm.type" placeholder="全部" clearable>
          <el-option v-for="item in COUPON_TYPE" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="全部" clearable>
          <el-option :value="1" label="启用" />
          <el-option :value="0" label="禁用" />
        </el-select>
      </el-form-item>
    </SearchCard>

    <TableCard>
      <template #title>优惠券列表</template>
      <template #actions>
        <el-button type="primary" @click="handleAdd">新增优惠券</el-button>
      </template>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="name" label="优惠券名称" min-width="160" show-overflow-tooltip />
        <el-table-column label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(COUPON_TYPE, row.type)" size="small">
              {{ statusMap(COUPON_TYPE, row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="面值/折扣" width="120" align="center">
          <template #default="{ row }">
            <span v-if="row.type === 1" class="text-danger">满{{ row.minAmount }}减{{ row.amount }}</span>
            <span v-else-if="row.type === 2" class="text-danger">{{ (row.amount * 10).toFixed(1) }}折</span>
            <span v-else class="text-danger">¥{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="领取/使用" width="120" align="center">
          <template #default="{ row }">{{ row.receiveCount || 0 }} / {{ row.useCount || 0 }}</template>
        </el-table-column>
        <el-table-column label="总量" width="80" align="center">
          <template #default="{ row }">{{ row.totalCount || 0 }}</template>
        </el-table-column>
        <el-table-column label="有效期" min-width="200">
          <template #default="{ row }">
            <div>{{ formatDate(row.startTime) }}</div>
            <div style="color:#909399;font-size:12px;">至 {{ formatDate(row.endTime) }}</div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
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

    <el-dialog v-model="dlgVisible" :title="editId ? '编辑优惠券' : '新增优惠券'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="优惠券名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入优惠券名称" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type" @change="onTypeChange">
            <el-radio v-for="item in COUPON_TYPE" :key="item.value" :value="item.value">{{ item.label }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.type === 1" label="最低消费" prop="minAmount">
          <el-input-number v-model="form.minAmount" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="面值" prop="amount">
          <el-input-number v-model="form.amount" :min="0" :precision="2" />
          <span v-if="form.type === 2" style="margin-left:8px;color:#909399;">%</span>
        </el-form-item>
        <el-form-item label="发放总量" prop="totalCount">
          <el-input-number v-model="form.totalCount" :min="1" />
        </el-form-item>
        <el-form-item label="有效期" prop="timeRange">
          <el-date-picker v-model="form.timeRange" type="datetimerange" range-separator="至" start-placeholder="开始时间" end-placeholder="结束时间" value-format="YYYY-MM-DD HH:mm:ss" />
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
import { getCouponList, createCoupon, updateCoupon, deleteCoupon, getCouponById } from '@/api/coupon'
import { formatDate, statusMap, statusType } from '@/utils/format'
import { COUPON_TYPE } from '@/utils/constants'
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

const searchForm = reactive({ name: '', type: '', status: '', pageNum: 1, pageSize: 10 })
const form = reactive({ name: '', type: 1, amount: 0, minAmount: 0, totalCount: 100, timeRange: [], status: 1 })
const rules = {
  name: [{ required: true, message: '请输入优惠券名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  amount: [{ required: true, message: '请输入面值', trigger: 'blur' }],
  totalCount: [{ required: true, message: '请输入发放总量', trigger: 'blur' }],
  timeRange: [{ required: true, message: '请选择有效期', trigger: 'change' }]
}

function onTypeChange() {
  form.amount = 0
  form.minAmount = 0
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getCouponList(searchForm)
    list.value = res.data?.records || res.data || []
    total.value = Number(res.data?.total) || list.value.length
  } catch {} finally { loading.value = false }
}

function handleReset() {
  Object.assign(searchForm, { name: '', type: '', status: '', pageNum: 1 })
  fetchList()
}

function handleAdd() {
  editId.value = null
  Object.assign(form, { name: '', type: 1, amount: 0, minAmount: 0, totalCount: 100, timeRange: [], status: 1 })
  dlgVisible.value = true
}

async function handleEdit(row) {
  editId.value = row.id
  try {
    const res = await getCouponById(row.id)
    const d = res.data || row
    Object.assign(form, { name: d.name, type: d.type, amount: d.amount, minAmount: d.minAmount || 0, totalCount: d.totalCount, timeRange: [d.startTime, d.endTime], status: d.status })
  } catch {
    Object.assign(form, { name: row.name, type: row.type, amount: row.amount, minAmount: row.minAmount || 0, totalCount: row.totalCount, timeRange: [row.startTime, row.endTime], status: row.status })
  }
  dlgVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const data = { name: form.name, type: form.type, amount: form.amount, minAmount: form.minAmount, totalCount: form.totalCount, startTime: form.timeRange[0], endTime: form.timeRange[1], status: form.status }
      if (editId.value) { await updateCoupon(editId.value, data); ElMessage.success('更新成功') }
      else { await createCoupon(data); ElMessage.success('新增成功') }
      dlgVisible.value = false
      fetchList()
    } catch {} finally { submitting.value = false }
  })
}

function handleDel(row) {
  ElMessageBox.confirm('确定删除该优惠券？', '提示', { type: 'warning' }).then(async () => {
    try { await deleteCoupon(row.id); ElMessage.success('删除成功'); fetchList() } catch {}
  })
}

onMounted(fetchList)
onActivated(fetchList)
</script>
