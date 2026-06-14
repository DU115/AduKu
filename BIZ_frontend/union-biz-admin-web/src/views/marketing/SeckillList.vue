<template>
  <div class="page-container">
    <!-- 搜索区域 -->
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

    <!-- 表格区域 -->
    <TableCard :show-pagination="true">
      <template #title>秒杀活动列表</template>
      <template #actions>
        <el-button type="primary" @click="handleAdd">新增秒杀</el-button>
      </template>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="name" label="活动名称" min-width="160" show-overflow-tooltip />
        <el-table-column label="活动时间" min-width="200">
          <template #default="{ row }">
            <div>{{ formatDate(row.startTime) }}</div>
            <div style="color: #909399; font-size: 12px;">至 {{ formatDate(row.endTime) }}</div>
          </template>
        </el-table-column>
        <el-table-column label="商品信息" min-width="200">
          <template #default="{ row }">
            <div v-if="row.products && row.products.length">
              <div v-for="p in row.products.slice(0, 2)" :key="p.id" class="product-info">
                <span>{{ p.productName || '-' }}</span>
                <span class="text-danger">¥{{ p.seckillPrice || '0.00' }}</span>
              </div>
              <div v-if="row.products.length > 2" class="text-secondary" style="font-size:12px;">
                +{{ row.products.length - 2 }}件商品
              </div>
            </div>
            <span v-else class="text-secondary">暂无商品</span>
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
        <PaginationBar
          v-model:pageNum="searchForm.pageNum"
          v-model:pageSize="searchForm.pageSize"
          :total="total"
          @change="fetchList"
        />
      </template>
    </TableCard>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dlgVisible" :title="editId ? '编辑秒杀' : '新增秒杀'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="活动名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入活动名称" />
        </el-form-item>
        <el-form-item label="活动时间" prop="timeRange">
          <el-date-picker
            v-model="form.timeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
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
import { getSeckillList, createSeckill, updateSeckill, deleteSeckill, getSeckillById } from '@/api/marketing'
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

const searchForm = reactive({
  name: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})

const form = reactive({
  name: '',
  timeRange: [],
  sort: 0,
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  timeRange: [{ required: true, message: '请选择活动时间', trigger: 'change' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getSeckillList(searchForm)
    list.value = res.data?.records || res.data || []
    total.value = Number(res.data?.total) || list.value.length
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

function handleReset() {
  searchForm.name = ''
  searchForm.status = ''
  searchForm.pageNum = 1
  fetchList()
}

function handleAdd() {
  editId.value = null
  Object.assign(form, { name: '', timeRange: [], sort: 0, status: 1 })
  dlgVisible.value = true
}

async function handleEdit(row) {
  editId.value = row.id
  try {
    const res = await getSeckillById(row.id)
    const data = res.data || row
    Object.assign(form, {
      name: data.name,
      timeRange: [data.startTime, data.endTime],
      sort: data.sort || 0,
      status: data.status
    })
  } catch {
    Object.assign(form, {
      name: row.name,
      timeRange: [row.startTime, row.endTime],
      sort: row.sort || 0,
      status: row.status
    })
  }
  dlgVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const data = {
        name: form.name,
        startTime: form.timeRange[0],
        endTime: form.timeRange[1],
        sort: form.sort,
        status: form.status
      }
      if (editId.value) {
        await updateSeckill(editId.value, data)
        ElMessage.success('更新成功')
      } else {
        await createSeckill(data)
        ElMessage.success('新增成功')
      }
      dlgVisible.value = false
      fetchList()
    } catch {
      // error handled by interceptor
    } finally {
      submitting.value = false
    }
  })
}

function handleDel(row) {
  ElMessageBox.confirm('确定删除该秒杀活动？', '提示', { type: 'warning' }).then(async () => {
    try {
      await deleteSeckill(row.id)
      ElMessage.success('删除成功')
      fetchList()
    } catch {
      // error handled by interceptor
    }
  })
}

onMounted(fetchList)
onActivated(fetchList)
</script>

<style scoped>
.product-info {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  font-size: 13px;
  line-height: 1.8;
}
</style>
