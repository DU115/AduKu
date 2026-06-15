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
      <template #title>
        <span>秒杀活动列表</span>
        <el-tag v-if="autoRefresh" type="success" size="small" style="margin-left: 12px;">
          自动刷新中（每30秒）
        </el-tag>
      </template>
      <template #actions>
        <el-button type="info" size="small" @click="toggleAutoRefresh">
          {{ autoRefresh ? '暂停刷新' : '开启自动刷新' }}
        </el-button>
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
        <el-table-column label="秒杀商品" min-width="280">
          <template #default="{ row }">
            <div v-if="row.products && row.products.length">
              <div v-for="p in row.products.slice(0, 3)" :key="p.id" class="product-info">
                <span>{{ p.productName || '-' }}</span>
                <span class="text-danger">¥{{ p.seckillPrice || '0.00' }}</span>
                <el-tag :type="p.seckillStock > 0 ? 'success' : 'danger'" size="small" style="margin-left: 4px;">
                  库存: {{ p.seckillStock ?? '-' }}
                </el-tag>
              </div>
              <div v-if="row.products.length > 3" class="text-secondary" style="font-size:12px;">
                +{{ row.products.length - 3 }}件商品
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
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link size="small" @click="handleManageProducts(row)">商品管理</el-button>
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

    <!-- 秒杀商品管理对话框 -->
    <el-dialog v-model="productDlgVisible" title="秒杀商品管理" width="900px" destroy-on-close>
      <div style="margin-bottom: 12px;">
        <el-button type="primary" size="small" @click="handleAddProduct">添加秒杀商品</el-button>
      </div>
      <el-table :data="productList" border stripe size="small">
        <el-table-column prop="productId" label="商品ID" width="80" align="center" />
        <el-table-column prop="productName" label="商品名称" min-width="160" show-overflow-tooltip />
        <el-table-column label="原价" width="100" align="center">
          <template #default="{ row }">
            <span>¥{{ row.originalPrice || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="秒杀价" width="120" align="center">
          <template #default="{ row }">
            <span class="text-danger">¥{{ row.seckillPrice || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="秒杀库存" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.seckillStock > 0 ? 'success' : 'danger'" size="small">
              {{ row.seckillStock ?? 0 }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="排序" width="80" align="center">
          <template #default="{ row }">
            <span>{{ row.sort ?? 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEditProduct(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelProduct(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 秒杀商品编辑对话框 -->
    <el-dialog v-model="productEditDlgVisible" :title="editProductId ? '编辑秒杀商品' : '添加秒杀商品'" width="600px" destroy-on-close>
      <el-form ref="productFormRef" :model="productForm" :rules="productRules" label-width="100px">
        <el-form-item label="选择商品" prop="productId" v-if="!editProductId">
          <el-select
            v-model="productForm.productId"
            filterable
            placeholder="请选择商品"
            style="width: 100%;"
            :loading="productSearching"
            @change="handleProductSelect"
          >
            <el-option
              v-for="p in productOptions"
              :key="p.id"
              :label="p.name"
              :value="p.id"
            >
              <div style="display: flex; align-items: center; gap: 10px;">
                <el-image v-if="p.image" :src="p.image" style="width: 40px; height: 40px; border-radius: 4px;" fit="cover" />
                <div>
                  <div style="font-size: 14px;">{{ p.name }}</div>
                  <div style="font-size: 12px; color: #999;">ID: {{ p.id }} | 原价: ¥{{ p.price }}</div>
                </div>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="商品信息" v-if="editProductId && selectedProduct">
          <div style="display: flex; align-items: center; gap: 12px; padding: 8px; background: #f5f7fa; border-radius: 6px; width: 100%;">
            <el-image v-if="selectedProduct.image" :src="selectedProduct.image" style="width: 60px; height: 60px; border-radius: 4px;" fit="cover" />
            <div>
              <div style="font-size: 14px; font-weight: 500;">{{ selectedProduct.name }}</div>
              <div style="font-size: 12px; color: #999;">ID: {{ selectedProduct.id }} | 原价: ¥{{ selectedProduct.price }}</div>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="秒杀价" prop="seckillPrice">
          <el-input-number v-model="productForm.seckillPrice" :min="0.01" :precision="2" :step="1" style="width: 100%;" />
          <div v-if="selectedProduct && selectedProduct.price" style="font-size: 12px; color: #909399; margin-top: 4px;">
            原价: ¥{{ selectedProduct.price }}
          </div>
        </el-form-item>
        <el-form-item label="秒杀库存" prop="seckillStock">
          <el-input-number v-model="productForm.seckillStock" :min="1" :step="1" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="productForm.sort" :min="0" :max="9999" />
          <span style="margin-left: 8px; font-size: 12px; color: #999;">数值越小越靠前</span>
        </el-form-item>
        <el-form-item label="展示状态" prop="status">
          <el-radio-group v-model="productForm.status">
            <el-radio :value="1">显示</el-radio>
            <el-radio :value="0">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="productEditDlgVisible = false">取消</el-button>
        <el-button type="primary" :loading="productSubmitting" @click="handleProductSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onActivated, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getSeckillList, createSeckill, updateSeckill, deleteSeckill, getSeckillById,
  getSeckillProducts, createSeckillProduct, updateSeckillProduct, deleteSeckillProduct
} from '@/api/marketing'
import { getProductList } from '@/api/product'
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

// 自动刷新
const autoRefresh = ref(true)
let refreshTimer = null
const REFRESH_INTERVAL = 30000 // 30秒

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

// 秒杀商品管理
const productDlgVisible = ref(false)
const productEditDlgVisible = ref(false)
const productSubmitting = ref(false)
const productList = ref([])
const currentActivityId = ref(null)
const editProductId = ref(null)
const productFormRef = ref(null)

// 商品搜索相关
const productSearching = ref(false)
const productOptions = ref([])
const selectedProduct = ref(null)

const productForm = reactive({
  productId: null,
  seckillPrice: null,
  seckillStock: 1,
  sort: 0,
  status: 1
})

const productRules = {
  productId: [{ required: true, message: '请选择商品', trigger: 'change' }],
  seckillPrice: [{ required: true, message: '请输入秒杀价', trigger: 'blur' }],
  seckillStock: [{ required: true, message: '请输入秒杀库存', trigger: 'blur' }]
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
    const data = res.data?.activity || res.data || row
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
  ElMessageBox.confirm('确定删除该秒杀活动？删除后关联的秒杀商品也会被删除。', '提示', { type: 'warning' }).then(async () => {
    try {
      await deleteSeckill(row.id)
      ElMessage.success('删除成功')
      fetchList()
    } catch {
      // error handled by interceptor
    }
  })
}

// ========== 秒杀商品管理 ==========

async function handleManageProducts(row) {
  currentActivityId.value = row.id
  productDlgVisible.value = true
  await loadProducts()
}

async function loadProducts() {
  try {
    const res = await getSeckillProducts(currentActivityId.value)
    productList.value = res.data || []
  } catch {
    productList.value = []
  }
}

/** 加载商品列表供选择 */
async function loadAllProducts() {
  productSearching.value = true
  try {
    const res = await getProductList({ pageNum: 1, pageSize: 100 })
    productOptions.value = res.data?.records || res.data || []
  } catch {
    productOptions.value = []
  } finally {
    productSearching.value = false
  }
}

/** 选中商品后更新选中信息 */
function handleProductSelect(productId) {
  const found = productOptions.value.find(p => p.id === productId)
  selectedProduct.value = found || null
}

function handleAddProduct() {
  editProductId.value = null
  selectedProduct.value = null
  productOptions.value = []
  Object.assign(productForm, { productId: null, seckillPrice: null, seckillStock: 1, sort: 0, status: 1 })
  productEditDlgVisible.value = true
  // 打开对话框时加载商品列表
  loadAllProducts()
}

function handleEditProduct(row) {
  editProductId.value = row.id
  selectedProduct.value = {
    id: row.productId,
    name: row.productName,
    image: row.productImage,
    price: row.originalPrice
  }
  Object.assign(productForm, {
    productId: row.productId,
    seckillPrice: Number(row.seckillPrice),
    seckillStock: row.seckillStock,
    sort: row.sort || 0,
    status: row.status
  })
  productEditDlgVisible.value = true
}

async function handleProductSubmit() {
  if (!productFormRef.value) return
  await productFormRef.value.validate(async (valid) => {
    if (!valid) return
    productSubmitting.value = true
    try {
      const data = {
        activityId: currentActivityId.value,
        productId: productForm.productId,
        seckillPrice: productForm.seckillPrice,
        seckillStock: productForm.seckillStock,
        sort: productForm.sort,
        status: productForm.status
      }
      if (editProductId.value) {
        await updateSeckillProduct(editProductId.value, data)
        ElMessage.success('更新秒杀商品成功')
      } else {
        await createSeckillProduct(data)
        ElMessage.success('新增秒杀商品成功')
      }
      productEditDlgVisible.value = false
      await loadProducts()
      fetchList() // 刷新主列表以更新商品信息
    } catch {
      // error handled by interceptor
    } finally {
      productSubmitting.value = false
    }
  })
}

function handleDelProduct(row) {
  ElMessageBox.confirm('确定删除该秒杀商品？', '提示', { type: 'warning' }).then(async () => {
    try {
      await deleteSeckillProduct(row.id)
      ElMessage.success('删除成功')
      await loadProducts()
      fetchList() // 刷新主列表
    } catch {
      // error handled by interceptor
    }
  })
}

// ========== 自动刷新 ==========

function startAutoRefresh() {
  stopAutoRefresh()
  if (autoRefresh.value) {
    refreshTimer = setInterval(() => {
      fetchList()
    }, REFRESH_INTERVAL)
  }
}

function stopAutoRefresh() {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
}

function toggleAutoRefresh() {
  autoRefresh.value = !autoRefresh.value
  if (autoRefresh.value) {
    startAutoRefresh()
    ElMessage.success('已开启自动刷新（每30秒）')
  } else {
    stopAutoRefresh()
    ElMessage.info('已暂停自动刷新')
  }
}

onMounted(() => {
  fetchList()
  startAutoRefresh()
})

onActivated(() => {
  fetchList()
  startAutoRefresh()
})

onUnmounted(() => {
  stopAutoRefresh()
})
</script>

<style scoped>
.product-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  line-height: 1.8;
}
</style>