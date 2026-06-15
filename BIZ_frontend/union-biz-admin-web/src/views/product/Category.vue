<template>
  <div class="category-container">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="分类名称">
          <el-input v-model="queryParams.name" placeholder="请输入分类名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.isShow" placeholder="全部" clearable>
            <el-option label="显示" :value="1" />
            <el-option label="隐藏" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="resetQuery">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作栏 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>商品分类</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增分类
          </el-button>
        </div>
      </template>

      <!-- 分类树形表格 -->
      <el-table
        :data="categoryList"
        :key="tableKey"
        row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        stripe
        style="width: 100%"
        v-loading="loading"
      >
        <el-table-column prop="name" label="分类名称" min-width="200">
          <template #default="{ row }">
            <img v-if="row.icon" :src="fixImageUrl(row.icon)" style="width: 20px; height: 20px; vertical-align: middle; margin-right: 8px;" />
            <el-icon v-else style="margin-right: 8px; vertical-align: middle; color: #909399;"><Menu /></el-icon>
            {{ row.name }}
          </template>
        </el-table-column>
        <el-table-column prop="level" label="层级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.level === 1 ? 'primary' : row.level === 2 ? 'success' : 'info'" size="small">
              {{ row.level === 1 ? '一级' : row.level === 2 ? '二级' : '三级' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="100" align="center" />
        <el-table-column prop="isShow" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.isShow"
              :active-value="1"
              :inactive-value="0"
              @change="handleShowChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="primary" link size="small" @click="handleAddChild(row)" v-if="row.level < 3">添加子分类</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="500px"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级分类">
          <el-tree-select
            v-model="form.pid"
            :data="parentCategoryList"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择上级分类（不选则为顶级分类）"
            clearable
            check-strictly
          />
        </el-form-item>
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="分类图标">
          <el-upload
            class="icon-uploader"
            action="/api/v1/admin/upload/image"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleIconSuccess"
          >
            <img v-if="form.icon" :src="fixImageUrl(form.icon)" class="icon-preview" />
            <el-icon v-else class="icon-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="分类层级" prop="level">
          <el-select v-model="form.level" placeholder="请选择分类层级">
            <el-option label="一级" :value="1" />
            <el-option label="二级" :value="2" />
            <el-option label="三级" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="是否显示">
          <el-radio-group v-model="form.isShow">
            <el-radio :value="1">显示</el-radio>
            <el-radio :value="0">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onActivated } from 'vue'
import { Search, Refresh, Plus, Menu } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCategoryList, createCategory, updateCategory, deleteCategory, updateCategoryShow } from '@/api/category'

// 将绝对URL转为相对路径，确保通过Vite代理访问
const fixImageUrl = (url) => {
  if (!url) return ''
  // 如果是绝对地址（如 http://localhost:8080/uploads/...），提取相对路径
  try {
    const urlObj = new URL(url)
    return urlObj.pathname
  } catch {
    // 不是完整URL，直接返回
    return url
  }
}

// 上传请求头（认证）
const uploadHeaders = computed(() => ({ Authorization: `Bearer ${localStorage.getItem('token')}` }))

// 查询参数
const queryParams = reactive({
  name: '',
  isShow: null
})

// 表格数据
const categoryList = ref([])
const parentCategoryList = ref([])
const loading = ref(false)
const tableKey = ref(0)

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('')
const submitLoading = ref(false)
const formRef = ref(null)
const isEdit = ref(false)
const editId = ref(null)

// 表单数据
const form = reactive({
  pid: null,
  name: '',
  icon: '',
  level: 1,
  sort: 0,
  isShow: 1
})

// 表单验证规则
const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  level: [{ required: true, message: '请选择分类层级', trigger: 'change' }]
}

// 获取分类列表
const fetchCategoryList = async () => {
  loading.value = true
  try {
    const res = await getCategoryList(queryParams)
    if (res.code === 200) {
      categoryList.value = res.data
      parentCategoryList.value = res.data
    }
  } catch (e) {
    console.error('获取分类列表失败', e)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  fetchCategoryList()
}

// 重置查询
const resetQuery = () => {
  queryParams.name = ''
  queryParams.isShow = null
  handleSearch()
}

// 新增分类
const handleAdd = () => {
  dialogTitle.value = '新增分类'
  isEdit.value = false
  editId.value = null
  form.pid = null
  form.level = 1
  dialogVisible.value = true
}

// 添加子分类
const handleAddChild = (row) => {
  dialogTitle.value = '添加子分类'
  isEdit.value = false
  editId.value = null
  form.pid = row.id
  form.level = row.level + 1
  dialogVisible.value = true
}

// 编辑分类
const handleEdit = (row) => {
  dialogTitle.value = '编辑分类'
  isEdit.value = true
  editId.value = row.id
  form.pid = row.pid
  form.name = row.name
  form.icon = row.icon
  form.level = row.level
  form.sort = row.sort
  form.isShow = row.isShow
  dialogVisible.value = true
}

// 删除分类
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该分类吗？删除后不可恢复！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteCategory(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        await fetchCategoryList()
        tableKey.value++
      }
    } catch (e) {
      console.error('删除失败', e)
    }
  }).catch(() => {})
}

// 修改显示状态
const handleShowChange = async (row) => {
  try {
    await updateCategoryShow(row.id, row.isShow)
    ElMessage.success('状态修改成功')
  } catch (e) {
    row.isShow = row.isShow === 1 ? 0 : 1
    console.error('修改状态失败', e)
  }
}

// 图标上传成功
const handleIconSuccess = (res) => {
  if (res.code === 200) {
    form.icon = res.data
    ElMessage.success('图标上传成功')
  }
}

// 提交表单
const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      if (isEdit.value) {
        await updateCategory(editId.value, form)
        ElMessage.success('修改成功')
      } else {
        await createCategory(form)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      fetchCategoryList()
    } catch (e) {
      console.error('提交失败', e)
    } finally {
      submitLoading.value = false
    }
  })
}

// 重置表单
const resetForm = () => {
  formRef.value?.resetFields()
  form.pid = null
  form.name = ''
  form.icon = ''
  form.level = 1
  form.sort = 0
  form.isShow = 1
}

onMounted(() => {
  fetchCategoryList()
})

onActivated(() => {
  fetchCategoryList()
})
</script>

<style scoped>
.category-container {
  padding: 0;
}
.search-card {
  margin-bottom: 20px;
}
.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
.table-card {
  margin-bottom: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.icon-uploader {
  width: 100px;
  height: 100px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  overflow: hidden;
}
.icon-uploader:hover {
  border-color: #409EFF;
}
.icon-uploader-icon {
  width: 100px;
  height: 100px;
  font-size: 28px;
  color: #8c939d;
  display: flex;
  justify-content: center;
  align-items: center;
}
.icon-preview {
  width: 100px;
  height: 100px;
  object-fit: contain;
}
</style>
