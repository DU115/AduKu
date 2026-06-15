<template>
  <div class="product-list">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="商品名称">
          <el-input v-model="queryParams.name" placeholder="请输入商品名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="商品分类">
          <el-cascader
            ref="categoryCascaderRef"
            v-model="queryParams.categoryId"
            :options="categoryOptions"
            :props="{ value: 'id', label: 'name', children: 'children', checkStrictly: true }"
            placeholder="请选择分类"
            clearable
            style="width: 200px"
            @change="handleCategoryChange"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.isShow" placeholder="全部" clearable style="width: 100px">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作栏 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <div>
            <el-button type="primary" @click="handleAdd">新增商品</el-button>
            <el-button type="success" @click="handleBatchAudit(1)" :disabled="!selectedIds.length">批量上架</el-button>
            <el-button type="warning" @click="handleBatchAudit(0)" :disabled="!selectedIds.length">批量下架</el-button>
            <el-button type="danger" @click="handleBatchDelete" :disabled="!selectedIds.length">批量删除</el-button>
          </div>
          <div>
            <el-button @click="handleExport">导出</el-button>
            <el-upload
              :show-file-list="false"
              :before-upload="handleImport"
              accept=".xlsx,.xls"
              style="display: inline-block; margin-left: 10px"
            >
              <el-button>导入</el-button>
            </el-upload>
          </div>
        </div>
      </template>

      <!-- 商品表格 -->
      <el-table
        v-loading="loading"
        :data="productList"
        :key="tableKey"
        border
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column label="商品信息" min-width="280">
          <template #default="{ row }">
            <div class="product-info">
              <el-image
                v-if="row.image"
                :src="row.image"
                fit="cover"
                class="product-image"
                :preview-src-list="getPreviewImages(row)"
              >
                <template #error>
                  <div class="image-error">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
                <template #placeholder>
                  <div class="image-loading">
                    <el-icon class="is-loading"><Loading /></el-icon>
                  </div>
                </template>
              </el-image>
              <div v-else class="image-placeholder">
                <el-icon><Picture /></el-icon>
              </div>
              <div class="product-detail">
                <p class="product-name">{{ row.name }}</p>
                <p class="product-price">
                  <span class="price">¥{{ row.price }}</span>
                  <span v-if="row.otPrice" class="ot-price">¥{{ row.otPrice }}</span>
                </p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="sales" label="销量" width="80" align="center" />
        <el-table-column prop="stock" label="库存" width="80" align="center" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isShow === 1 ? 'success' : 'info'" size="small">
              {{ row.isShow === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button
              :type="row.isShow === 1 ? 'warning' : 'success'"
              link size="small"
              @click="handleAudit(row)"
            >
              {{ row.isShow === 1 ? '下架' : '上架' }}
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchList"
          @current-change="fetchList"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onActivated } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Picture, Loading } from '@element-plus/icons-vue'
import { getProductList, deleteProduct, auditProduct, batchAudit, batchDeleteProduct, exportProduct, importProduct } from '@/api/product'
import { getCategoryList } from '@/api/category'

const router = useRouter()
const loading = ref(false)
const productList = ref([])
const total = ref(0)
const selectedIds = ref([])
const categoryOptions = ref([])
const categoryCascaderRef = ref(null)
const tableKey = ref(0)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: '',
  categoryId: null,
  isShow: null
})

/** 获取商品列表 */
const fetchList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (Array.isArray(params.categoryId)) {
      params.categoryId = params.categoryId[params.categoryId.length - 1]
    }
    const res = await getProductList(params)
    productList.value = res.data?.list || []
    total.value = Number(res.data?.total) || 0
  } catch (e) {
    console.error('获取商品列表失败', e)
  } finally {
    loading.value = false
  }
}

const handleCategoryChange = () => {
  categoryCascaderRef.value?.togglePopperVisible(false)
}

/** 获取分类树 */
const fetchCategories = async () => {
  try {
    const res = await getCategoryList()
    categoryOptions.value = res.data || []
  } catch (e) {
    console.error('获取分类失败', e)
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  fetchList()
}

const resetQuery = () => {
  queryParams.name = ''
  queryParams.categoryId = null
  queryParams.isShow = null
  queryParams.pageNum = 1
  fetchList()
}

const getPreviewImages = (row) => {
  const images = []
  if (row.image) images.push(row.image)
  if (row.images && row.images.length > 0) {
    row.images.forEach(img => {
      if (img && !images.includes(img)) images.push(img)
    })
  }
  return images
}

const handleSelectionChange = (rows) => {
  selectedIds.value = rows.map(r => r.id)
}

const handleAdd = () => {
  router.push('/product/add')
}

const handleEdit = (row) => {
  router.push(`/product/edit/${row.id}`)
}

const handleAudit = async (row) => {
  const isShow = row.isShow === 1 ? 0 : 1
  try {
    await auditProduct(row.id, isShow)
    ElMessage.success(isShow === 1 ? '上架成功' : '下架成功')
    fetchList()
  } catch (e) {
    console.error(e)
  }
}

const handleBatchAudit = async (isShow) => {
  try {
    await batchAudit(selectedIds.value, isShow)
    ElMessage.success('操作成功')
    fetchList()
  } catch (e) {
    console.error(e)
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该商品？', '提示', { type: 'warning' }).then(async () => {
    try {
      await deleteProduct(row.id)
      ElMessage.success('删除成功')
      await fetchList()
      tableKey.value++
    } catch (e) {
      console.error(e)
    }
  }).catch(() => {})
}

const handleBatchDelete = () => {
  ElMessageBox.confirm(`确定删除选中的${selectedIds.value.length}个商品？`, '提示', { type: 'warning' }).then(async () => {
    try {
      await batchDeleteProduct(selectedIds.value)
      ElMessage.success('删除成功')
      await fetchList()
      tableKey.value++
    } catch (e) {
      console.error(e)
    }
  }).catch(() => {})
}

const handleExport = async () => {
  try {
    const res = await exportProduct()
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '商品数据.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
  } catch (e) {
    console.error(e)
  }
}

const handleImport = async (file) => {
  try {
    await importProduct(file)
    ElMessage.success('导入成功')
    fetchList()
  } catch (e) {
    console.error(e)
  }
  return false
}

onMounted(() => {
  fetchList()
  fetchCategories()
})

onActivated(() => {
  fetchList()
})
</script>

<style scoped>
.search-card {
  margin-bottom: 16px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.product-info {
  display: flex;
  align-items: center;
  gap: 10px;
}
.product-image {
  width: 60px;
  height: 60px;
  border-radius: 4px;
  flex-shrink: 0;
}
.image-error,
.image-loading,
.image-placeholder {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 60px;
  height: 60px;
  background-color: #f5f7fa;
  color: #c0c4cc;
  font-size: 20px;
  border-radius: 4px;
  flex-shrink: 0;
}
.product-name {
  font-size: 14px;
  color: #303133;
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.price {
  color: #f56c6c;
  font-weight: bold;
  margin-right: 8px;
}
.ot-price {
  color: #c0c4cc;
  text-decoration: line-through;
  font-size: 12px;
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>