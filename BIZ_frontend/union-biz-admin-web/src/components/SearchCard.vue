<template>
  <el-card class="search-card" shadow="never">
    <el-form :model="model" inline @submit.prevent>
      <slot></slot>
      <el-form-item>
        <el-button type="primary" :icon="Search" :loading="loading" @click="$emit('search')">查询</el-button>
        <el-button :icon="Refresh" @click="$emit('reset')">重置</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { Search, Refresh } from '@element-plus/icons-vue'

defineProps({
  model: { type: Object, default: () => ({}) },
  loading: { type: Boolean, default: false }
})

defineEmits(['search', 'reset'])
</script>

<style scoped>
.search-card {
  margin-bottom: 16px;
}
.search-card :deep(.el-card__body) {
  padding-bottom: 2px;
}
.search-card :deep(.el-form-item) {
  margin-bottom: 16px;
}
</style>
