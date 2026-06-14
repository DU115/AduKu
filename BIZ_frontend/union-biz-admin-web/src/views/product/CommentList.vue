<template>
  <div class="comment-list">
    <el-card>
      <template #header><span>评论管理</span></template>
      <el-form :inline="true" :model="queryParams" style="margin-bottom: 16px">
        <el-form-item label="商品名称">
          <el-input v-model="queryParams.productName" placeholder="请输入" clearable @keyup.enter="fetchList" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchList">搜索</el-button>
        </el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="commentList" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="productName" label="商品名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="nickname" label="用户" width="120" />
        <el-table-column label="评分" width="120" align="center">
          <template #default="{ row }">
            <span>{{ '★'.repeat(row.star) }}{{ '☆'.repeat(5 - row.star) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评论内容" min-width="200" show-overflow-tooltip />
        <el-table-column label="显示" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isShow === 1 ? 'success' : 'info'" size="small">{{ row.isShow === 1 ? '是' : '否' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="display:flex;justify-content:flex-end;margin-top:16px">
        <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize" :page-sizes="[10,20,50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="fetchList" @current-change="fetchList" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted,onActivated } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCommentList, deleteComment } from '@/api/comment'

const loading = ref(false)
const commentList = ref([])
const total = ref(0)
const queryParams = reactive({ pageNum: 1, pageSize: 10, productName: '' })

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getCommentList(queryParams)
    commentList.value = res.data || []
    total.value = res.data?.length || 0
  } catch (e) { console.error(e) } finally { loading.value = false }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该评论？', '提示', { type: 'warning' }).then(async () => {
    try { await deleteComment(row.id); ElMessage.success('删除成功'); fetchList() } catch (e) { console.error(e) }
  })
}

onMounted(fetchList)
onActivated(fetchList)
</script>