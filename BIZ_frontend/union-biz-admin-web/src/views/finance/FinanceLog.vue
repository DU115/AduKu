<template>
  <div class="page-container">
    <SearchCard :model="searchForm" :loading="loading" @search="fetchList" @reset="handleReset">
      <el-form-item label="类型">
        <el-select v-model="searchForm.type" placeholder="全部" clearable>
          <el-option v-for="item in BALANCE_TYPE" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
    </SearchCard>

    <!-- 概览卡片 -->
    <el-row :gutter="16" style="margin-bottom: 16px;">
      <el-col :span="8">
        <el-card shadow="never">
          <div class="overview-item">
            <span class="overview-label">总充值</span>
            <span class="overview-value text-success">¥{{ overview.totalRecharge || '0.00' }}</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never">
          <div class="overview-item">
            <span class="overview-label">总消费</span>
            <span class="overview-value text-primary">¥{{ overview.totalConsume || '0.00' }}</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never">
          <div class="overview-item">
            <span class="overview-label">总佣金</span>
            <span class="overview-value text-warning">¥{{ overview.totalCommission || '0.00' }}</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <TableCard>
      <template #title>资金明细</template>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column label="用户" min-width="140">
          <template #default="{ row }">
            <div>{{ row.userName || row.nickname || '-' }}</div>
            <div style="color:#909399;font-size:12px;">{{ row.phone || '' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(BALANCE_TYPE, row.type)" size="small">
              {{ statusMap(BALANCE_TYPE, row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="120" align="center">
          <template #default="{ row }">
            <span :class="row.amount > 0 ? 'text-success' : 'text-danger'" class="font-bold">
              {{ row.amount > 0 ? '+' : '' }}{{ row.amount || '0.00' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="变动后余额" width="120" align="center">
          <template #default="{ row }">¥{{ row.balanceAfter || '0.00' }}</template>
        </el-table-column>
        <el-table-column label="说明" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">{{ row.description || '-' }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="170" />
      </el-table>

      <template #pagination>
        <PaginationBar v-model:pageNum="searchForm.pageNum" v-model:pageSize="searchForm.pageSize" :total="total" @change="fetchList" />
      </template>
    </TableCard>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onActivated } from 'vue'
import { getBalanceLogs, getFinanceOverview } from '@/api/finance'
import { statusMap, statusType } from '@/utils/format'
import { BALANCE_TYPE } from '@/utils/constants'
import SearchCard from '@/components/SearchCard.vue'
import TableCard from '@/components/TableCard.vue'
import PaginationBar from '@/components/PaginationBar.vue'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const overview = ref({})

const searchForm = reactive({ type: '', pageNum: 1, pageSize: 10 })

async function fetchList() {
  loading.value = true
  try {
    const res = await getBalanceLogs(searchForm)
    list.value = res.data?.records || res.data || []
    total.value = Number(res.data?.total) || list.value.length
  } catch {} finally { loading.value = false }
}

async function fetchOverview() {
  try {
    const res = await getFinanceOverview()
    overview.value = res.data || {}
  } catch {}
}

function handleReset() {
  Object.assign(searchForm, { type: '', pageNum: 1 })
  fetchList()
}

onMounted(() => {
  fetchList()
  fetchOverview()
})

onActivated(() => {
  fetchList()
})
</script>

<style scoped>
.overview-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.overview-label {
  font-size: 14px;
  color: #909399;
}
.overview-value {
  font-size: 24px;
  font-weight: 600;
}
</style>
