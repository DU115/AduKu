<template>
  <div class="page-container">
    <TableCard :show-pagination="false">
      <template #title>菜单管理</template>
      <template #actions>
        <el-button type="primary" @click="handleAdd()">新增菜单</el-button>
      </template>

      <el-table v-loading="loading" :data="menuTree" border stripe row-key="id" :tree-props="{ children: 'children' }">
        <el-table-column prop="name" label="菜单名称" min-width="180" />
        <el-table-column label="图标" width="80" align="center">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" min-width="160" show-overflow-tooltip />
        <el-table-column prop="component" label="组件路径" min-width="200" show-overflow-tooltip />
        <el-table-column label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(MENU_TYPE, row.type)" size="small">
              {{ statusMap(MENU_TYPE, row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="permission" label="权限标识" min-width="160" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button v-if="row.type !== 2" type="primary" link size="small" @click="handleAdd(row)">新增</el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDel(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </TableCard>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dlgVisible" :title="editId ? '编辑菜单' : '新增菜单'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级菜单">
          <el-tree-select
            v-model="form.parentId"
            :data="menuOptions"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择上级菜单（不选则为顶级）"
            clearable
            check-strictly
          />
        </el-form-item>
        <el-form-item label="菜单类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio v-for="item in MENU_TYPE" :key="item.value" :value="item.value">{{ item.label }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item v-if="form.type !== 2" label="路由路径">
          <el-input v-model="form.path" placeholder="如：/product/list" />
        </el-form-item>
        <el-form-item v-if="form.type === 1" label="组件路径">
          <el-input v-model="form.component" placeholder="如：views/product/ProductList" />
        </el-form-item>
        <el-form-item v-if="form.type === 2" label="权限标识">
          <el-input v-model="form.permission" placeholder="如：product:info:add" />
        </el-form-item>
        <el-form-item v-if="form.type !== 2" label="图标">
          <el-input v-model="form.icon" placeholder="如：ShoppingBag" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="9999" />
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
import { ref, reactive, computed, onMounted,onActivated } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMenuList, createMenu, updateMenu, deleteMenu, getMenuById } from '@/api/system'
import { statusMap, statusType } from '@/utils/format'
import { MENU_TYPE } from '@/utils/constants'
import TableCard from '@/components/TableCard.vue'

const loading = ref(false)
const submitting = ref(false)
const menuTree = ref([])
const dlgVisible = ref(false)
const editId = ref(null)
const formRef = ref(null)

const form = reactive({ parentId: null, name: '', type: 0, path: '', component: '', permission: '', icon: '', sort: 0, status: 1 })
const rules = {
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择菜单类型', trigger: 'change' }]
}

// 构建菜单树选项（用于上级菜单选择）
const menuOptions = computed(() => {
  function buildTree(list) {
    return list.map(item => ({
      id: item.id,
      name: item.name,
      children: item.children ? buildTree(item.children) : []
    }))
  }
  return [{ id: 0, name: '顶级菜单', children: buildTree(menuTree.value) }]
})

async function fetchList() {
  loading.value = true
  try {
    const res = await getMenuList()
    menuTree.value = res.data || []
  } catch {} finally { loading.value = false }
}

function handleAdd(parent) {
  editId.value = null
  Object.assign(form, {
    parentId: parent?.id || null,
    name: '', type: 0, path: '', component: '', permission: '', icon: '', sort: 0, status: 1
  })
  dlgVisible.value = true
}

async function handleEdit(row) {
  editId.value = row.id
  try {
    const res = await getMenuById(row.id)
    const d = res.data || row
    Object.assign(form, {
      parentId: d.parentId, name: d.name, type: d.type, path: d.path || '',
      component: d.component || '', permission: d.permission || '', icon: d.icon || '',
      sort: d.sort || 0, status: d.status
    })
  } catch {
    Object.assign(form, {
      parentId: row.parentId, name: row.name, type: row.type, path: row.path || '',
      component: row.component || '', permission: row.permission || '', icon: row.icon || '',
      sort: row.sort || 0, status: row.status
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
      if (editId.value) { await updateMenu(editId.value, form); ElMessage.success('更新成功') }
      else { await createMenu(form); ElMessage.success('新增成功') }
      dlgVisible.value = false
      fetchList()
    } catch {} finally { submitting.value = false }
  })
}

function handleDel(row) {
  ElMessageBox.confirm('确定删除该菜单？删除后子菜单也将被删除。', '提示', { type: 'warning' }).then(async () => {
    try { await deleteMenu(row.id); ElMessage.success('删除成功'); fetchList() } catch {}
  })
}

onMounted(fetchList)
onActivated(fetchList)
</script>
