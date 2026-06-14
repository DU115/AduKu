<template>
  <div class="page-container">
    <SearchCard :model="searchForm" :loading="loading" @search="fetchList" @reset="handleReset">
      <el-form-item label="操作模块">
        <el-input v-model="searchForm.module" placeholder="请输入模块名" clearable />
      </el-form-item>
      <el-form-item label="操作人">
        <el-input v-model="searchForm.operName" placeholder="请输入操作人" clearable />
      </el-form-item>
    </SearchCard>

    <TableCard>
      <template #title>操作日志</template>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="module" label="操作模块" width="120" />
        <el-table-column prop="operation" label="操作内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="method" label="请求方法" width="100" align="center" />
        <el-table-column prop="operName" label="操作人" width="120" />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="170" />
      </el-table>

      <template #pagination>
        <PaginationBar v-model:pageNum="searchForm.pageNum" v-model:pageSize="searchForm.pageSize" :total="total" @change="fetchList" />
      </template>
    </TableCard>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted,onActivated } from 'vue'
import request from '@/utils/request'
import SearchCard from '@/components/SearchCard.vue'
import TableCard from '@/components/TableCard.vue'
import PaginationBar from '@/components/PaginationBar.vue'

const loading = ref(false)
const list = ref([])
const total = ref(0)

const searchForm = reactive({ module: '', operName: '', pageNum: 1, pageSize: 10 })

async function fetchList() {
  loading.value = true
  try {
    const res = await request({ url: '/maintenance/log/list', method: 'get', params: searchForm })
    list.value = res.data?.records || res.data || []
    total.value = Number(res.data?.total) || list.value.length
  } catch {} finally { loading.value = false }
}

function handleReset() {
  Object.assign(searchForm, { module: '', operName: '', pageNum: 1 })
  fetchList()
}

onMounted(fetchList)
onActivated(fetchList)
</script>
