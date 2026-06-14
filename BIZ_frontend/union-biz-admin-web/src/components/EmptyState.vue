<template>
  <div class="empty-state">
    <el-icon :size="size" class="empty-state__icon"><component :is="icon" /></el-icon>
    <p class="empty-state__text">{{ text }}</p>
    <div v-if="$slots.default" class="empty-state__action">
      <slot></slot>
    </div>
  </div>
</template>

<script setup>
import { DocumentDelete } from '@element-plus/icons-vue'

defineProps({
  text: { type: String, default: '暂无数据' },
  icon: { type: [String, Object], default: () => DocumentDelete },
  size: { type: Number, default: 64 }
})
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
}
.empty-state__icon {
  color: #c0c4cc;
  margin-bottom: 12px;
}
.empty-state__text {
  font-size: 14px;
  color: #909399;
  margin: 0;
}
.empty-state__action {
  margin-top: 16px;
}
</style>
