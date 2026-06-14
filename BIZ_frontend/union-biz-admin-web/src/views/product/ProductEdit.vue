<template>
  <div class="product-edit">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑商品' : '新增商品' }}</span>
          <el-button @click="router.back()">返回</el-button>
        </div>
      </template>
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px" style="max-width: 800px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品分类" prop="categoryId">
          <el-cascader ref="categoryCascaderRef" v-model="formData.categoryId" :options="categoryOptions" :props="{ value: 'id', label: 'name', children: 'children', checkStrictly: true }" placeholder="请选择分类" style="width: 100%" @change="handleCategoryChange" />
        </el-form-item>
        <el-form-item label="商品价格" prop="price">
          <el-input-number v-model="formData.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="原价">
          <el-input-number v-model="formData.otPrice" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="formData.stock" :min="0" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="formData.sort" :min="0" />
        </el-form-item>
        <el-form-item label="商品主图">
          <el-upload :action="uploadUrl" :headers="uploadHeaders" :show-file-list="false" :on-success="handleImageSuccess" accept="image/*">
            <el-image v-if="formData.image" :src="formData.image" fit="cover" style="width: 120px; height: 120px" />
            <el-icon v-else style="font-size: 28px; color: #8c939d"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input v-model="formData.description" type="textarea" :rows="6" placeholder="请输入商品描述" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
          <el-button @click="router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>
<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getProductById, createProduct, updateProduct } from '@/api/product'
import { getCategoryList } from '@/api/category'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const categoryOptions = ref([])
const categoryCascaderRef = ref(null)
const isEdit = computed(() => !!route.params.id)
const uploadUrl = '/api/v1/admin/upload/image'
const uploadHeaders = computed(() => ({ Authorization: `Bearer ${localStorage.getItem('token')}` }))
const formData = reactive({ name: '', categoryId: null, price: 0, otPrice: 0, stock: 0, sort: 0, image: '', description: '' })
const rules = { name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }], categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }], price: [{ required: true, message: '请输入商品价格', trigger: 'blur' }], stock: [{ required: true, message: '请输入库存', trigger: 'blur' }] }
const fetchCategories = async () => { try { const res = await getCategoryList(); categoryOptions.value = res.data || [] } catch (e) { console.error(e) } }
const handleCategoryChange = () => { categoryCascaderRef.value?.togglePopperVisible(false) }
const fetchDetail = async () => { if (!route.params.id) return; try { const res = await getProductById(route.params.id); const data = res.data; Object.assign(formData, { name: data.name, categoryId: data.categoryId, price: data.price, otPrice: data.otPrice, stock: data.stock, sort: data.sort, image: data.image, description: data.description }) } catch (e) { console.error(e) } }
const handleImageSuccess = (res) => { if (res.code === 200) formData.image = res.data }
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const params = { ...formData }
      if (Array.isArray(params.categoryId)) params.categoryId = params.categoryId[params.categoryId.length - 1]
      if (isEdit.value) { await updateProduct(route.params.id, params); ElMessage.success('修改成功') } else { await createProduct(params); ElMessage.success('新增成功') }
      router.push('/product/list')
    } catch (e) { console.error(e) } finally { submitting.value = false }
  })
}
onMounted(() => { fetchCategories(); fetchDetail() })
</script>
<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
