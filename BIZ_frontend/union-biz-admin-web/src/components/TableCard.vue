<template>
  <el-card shadow="never" class="table-card">
    <template #header>
      <div class="table-card__header">
        <div class="table-card__title">
          <slot name="title"></slot>
        </div>
        <div class="table-card__actions">
          <slot name="actions"></slot>
        </div>
      </div>
    </template>
    <slot></slot>
    <div v-if="showPagination" class="pagination-wrapper">
      <slot name="pagination"></slot>
    </div>
  </el-card>
</template>

<script setup>
defineProps({
  showPagination: { type: Boolean, default: true }
})
</script>

<style scoped>
.table-card {
  margin-bottom: 16px;
}
.table-card :deep(.el-card__header) {
  padding: 12px 20px;
  border-bottom: 1px solid #f2f6fc;
}
.table-card__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.table-card__title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}
.table-card__actions {
  display: flex;
  gap: 8px;
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding: 16px 0 4px;
}
</style>
