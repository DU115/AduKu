<template>
  <div class="page-container">
    <SearchCard :model="searchForm" :loading="loading" @search="fetchList" @reset="handleReset">
      <el-form-item label="模板名称">
        <el-input v-model="searchForm.name" placeholder="请输入模板名称" clearable />
      </el-form-item>
    </SearchCard>

    <TableCard>
      <template #title>运费模板列表</template>
      <template #actions>
        <el-button type="primary" @click="handleAdd">新增模板</el-button>
      </template>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="name" label="模板名称" min-width="160" />
        <el-table-column label="计费方式" width="100" align="center">
          <template #default="{ row }">
            {{ row.valuationType === 1 ? '按件数' : row.valuationType === 2 ? '按重量' : '按体积' }}
          </template>
        </el-table-column>
        <el-table-column label="包邮条件" width="140" align="center">
          <template #default="{ row }">
            <span v-if="row.freeShipping">满{{ row.freeShippingAmount }}件包邮</span>
            <span v-else class="text-secondary">无</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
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

    <el-dialog v-model="dlgVisible" :title="editId ? '编辑运费模板' : '新增运费模板'" width="650px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="模板名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入模板名称" />
        </el-form-item>
        <el-form-item label="计费方式" prop="valuationType">
          <el-radio-group v-model="form.valuationType">
            <el-radio :value="1">按件数</el-radio>
            <el-radio :value="2">按重量</el-radio>
            <el-radio :value="3">按体积</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-divider content-position="left">运费规则</el-divider>
        <div v-for="(rule, idx) in form.rules" :key="idx" class="freight-rule">
          <el-row :gutter="12">
            <el-col :span="6">
              <el-input v-model="rule.regionName" placeholder="地区" readonly @click="selectRegion(idx)" />
            </el-col>
            <el-col :span="4">
              <el-input-number v-model="rule.firstUnit" :min="0" :precision="2" size="small" placeholder="首件" />
            </el-col>
            <el-col :span="4">
              <el-input-number v-model="rule.firstPrice" :min="0" :precision="2" size="small" placeholder="首费" />
            </el-col>
            <el-col :span="4">
              <el-input-number v-model="rule.additionalUnit" :min="0" :precision="2" size="small" placeholder="续件" />
            </el-col>
            <el-col :span="4">
              <el-input-number v-model="rule.additionalPrice" :min="0" :precision="2" size="small" placeholder="续费" />
            </el-col>
            <el-col :span="2">
              <el-button type="danger" link @click="form.rules.splice(idx, 1)">删除</el-button>
            </el-col>
          </el-row>
        </div>
        <el-button type="primary" link @click="addRule">+ 添加规则</el-button>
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
import { getFreightTemplateList, createFreightTemplate, updateFreightTemplate, deleteFreightTemplate, getFreightTemplateById } from '@/api/system'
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

const searchForm = reactive({ name: '', pageNum: 1, pageSize: 10 })
const form = reactive({
  name: '', valuationType: 1, status: 1,
  rules: [{ regionName: '全国', firstUnit: 1, firstPrice: 0, additionalUnit: 1, additionalPrice: 0 }]
})
const rules = {
  name: [{ required: true, message: '请输入模板名称', trigger: 'blur' }],
  valuationType: [{ required: true, message: '请选择计费方式', trigger: 'change' }]
}

function addRule() {
  form.rules.push({ regionName: '全国', firstUnit: 1, firstPrice: 0, additionalUnit: 1, additionalPrice: 0 })
}

function selectRegion(idx) {
  // 可扩展为地区选择器
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getFreightTemplateList(searchForm)
    list.value = res.data?.records || res.data || []
    total.value = Number(res.data?.total) || list.value.length
  } catch {} finally { loading.value = false }
}

function handleReset() {
  Object.assign(searchForm, { name: '', pageNum: 1 })
  fetchList()
}

function handleAdd() {
  editId.value = null
  Object.assign(form, {
    name: '', valuationType: 1, status: 1,
    rules: [{ regionName: '全国', firstUnit: 1, firstPrice: 0, additionalUnit: 1, additionalPrice: 0 }]
  })
  dlgVisible.value = true
}

async function handleEdit(row) {
  editId.value = row.id
  try {
    const res = await getFreightTemplateById(row.id)
    const d = res.data || row
    Object.assign(form, { name: d.name, valuationType: d.valuationType, status: d.status })
    form.rules = d.rules || d.regions || [{ regionName: '全国', firstUnit: 1, firstPrice: 0, additionalUnit: 1, additionalPrice: 0 }]
  } catch {
    Object.assign(form, { name: row.name, valuationType: row.valuationType, status: row.status })
    form.rules = row.rules || [{ regionName: '全国', firstUnit: 1, firstPrice: 0, additionalUnit: 1, additionalPrice: 0 }]
  }
  dlgVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const data = { ...form }
      if (editId.value) { await updateFreightTemplate(editId.value, data); ElMessage.success('更新成功') }
      else { await createFreightTemplate(data); ElMessage.success('新增成功') }
      dlgVisible.value = false
      fetchList()
    } catch {} finally { submitting.value = false }
  })
}

function handleDel(row) {
  ElMessageBox.confirm('确定删除该运费模板？', '提示', { type: 'warning' }).then(async () => {
    try { await deleteFreightTemplate(row.id); ElMessage.success('删除成功'); fetchList() } catch {}
  })
}

onMounted(fetchList)
onActivated(fetchList)
</script>

<style scoped>
.freight-rule {
  margin-bottom: 12px;
  padding: 12px;
  background: #fafafa;
  border-radius: 4px;
}
</style>
