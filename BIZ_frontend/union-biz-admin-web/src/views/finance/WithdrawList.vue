<template>
  <div class="page-container">
    <SearchCard :model="searchForm" :loading="loading" @search="fetchList" @reset="handleReset">
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="全部" clearable>
          <el-option v-for="item in WITHDRAW_STATUS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
    </SearchCard>

    <TableCard>
      <template #title>提现审核</template>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column label="用户信息" min-width="160">
          <template #default="{ row }">
            <div>{{ row.userName || row.nickname || '-' }}</div>
            <div style="color:#909399;font-size:12px;">{{ row.phone || '' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="提现金额" width="120" align="center">
          <template #default="{ row }">
            <span class="text-danger font-bold">¥{{ row.amount || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="提现方式" width="100" align="center">
          <template #default="{ row }">{{ row.payType || '-' }}</template>
        </el-table-column>
        <el-table-column label="账户信息" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">{{ row.accountInfo || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(WITHDRAW_STATUS, row.status)" size="small">
              {{ statusMap(WITHDRAW_STATUS, row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="170" />
        <el-table-column label="审核时间" width="170">
          <template #default="{ row }">{{ row.auditTime || '-' }}</template>
        </el-table-column>
        <el-table-column label="备注" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">{{ row.remark || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" link size="small" @click="handleAudit(row, true)">通过</el-button>
              <el-button type="danger" link size="small" @click="handleAudit(row, false)">拒绝</el-button>
            </template>
            <span v-else class="text-secondary">已审核</span>
          </template>
        </el-table-column>
      </el-table>

      <template #pagination>
        <PaginationBar v-model:pageNum="searchForm.pageNum" v-model:pageSize="searchForm.pageSize" :total="total" @change="fetchList" />
      </template>
    </TableCard>

    <!-- 审核对话框 -->
    <el-dialog v-model="auditDlgVisible" :title="auditForm.agree ? '审核通过' : '审核拒绝'" width="450px">
      <el-form ref="auditFormRef" :model="auditForm" label-width="80px">
        <el-form-item label="备注">
          <el-input v-model="auditForm.remark" type="textarea" :rows="3" placeholder="请输入审核备注（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditDlgVisible = false">取消</el-button>
        <el-button :type="auditForm.agree ? 'success' : 'danger'" :loading="submitting" @click="submitAudit">
          {{ auditForm.agree ? '确认通过' : '确认拒绝' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted,onActivated } from 'vue'
import { ElMessage } from 'element-plus'
import { getWithdrawList, auditWithdraw } from '@/api/finance'
import { statusMap, statusType } from '@/utils/format'
import { WITHDRAW_STATUS } from '@/utils/constants'
import SearchCard from '@/components/SearchCard.vue'
import TableCard from '@/components/TableCard.vue'
import PaginationBar from '@/components/PaginationBar.vue'

const loading = ref(false)
const submitting = ref(false)
const list = ref([])
const total = ref(0)
const auditDlgVisible = ref(false)
const auditFormRef = ref(null)
const currentRow = ref(null)

const searchForm = reactive({ status: '', pageNum: 1, pageSize: 10 })
const auditForm = reactive({ agree: true, remark: '' })

async function fetchList() {
  loading.value = true
  try {
    const res = await getWithdrawList(searchForm)
    list.value = res.data?.records || res.data || []
    total.value = Number(res.data?.total) || list.value.length
  } catch {} finally { loading.value = false }
}

function handleReset() {
  searchForm.status = ''
  searchForm.pageNum = 1
  fetchList()
}

function handleAudit(row, agree) {
  currentRow.value = row
  auditForm.agree = agree
  auditForm.remark = ''
  auditDlgVisible.value = true
}

async function submitAudit() {
  submitting.value = true
  try {
    await auditWithdraw(currentRow.value.id, auditForm)
    ElMessage.success(auditForm.agree ? '已通过' : '已拒绝')
    auditDlgVisible.value = false
    fetchList()
  } catch {} finally { submitting.value = false }
}

onMounted(fetchList)
onActivated(fetchList)
</script>
