<template>
  <div class="image-upload">
    <el-upload
      :action="action"
      :headers="headers"
      :show-file-list="false"
      :before-upload="beforeUpload"
      :on-success="onSuccess"
      accept="image/*"
    >
      <div v-if="modelValue" class="image-upload__preview">
        <img :src="modelValue" class="image-upload__img" />
        <div class="image-upload__overlay">
          <el-icon><Plus /></el-icon>
          <span>更换</span>
        </div>
        <el-icon
          class="image-upload__delete"
          :size="18"
          @click.stop="handleRemove"
        ><Close /></el-icon>
      </div>
      <div v-else class="image-upload__empty">
        <el-icon :size="24"><Plus /></el-icon>
        <span>{{ placeholder }}</span>
      </div>
    </el-upload>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Plus, Close } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: { type: String, default: '' },
  action: { type: String, default: '/api/v1/admin/upload/image' },
  maxSize: { type: Number, default: 5 }, // MB
  placeholder: { type: String, default: '上传图片' }
})

const emit = defineEmits(['update:modelValue'])

const headers = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token') || ''}`
}))

function beforeUpload(file) {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (file.size / 1024 / 1024 > props.maxSize) {
    ElMessage.error(`图片大小不能超过 ${props.maxSize}MB`)
    return false
  }
  return true
}

function onSuccess(res) {
  if (res.code === 200) {
    emit('update:modelValue', res.data)
  } else {
    ElMessage.error(res.msg || '上传失败')
  }
}

function handleRemove() {
  emit('update:modelValue', '')
}
</script>

<style scoped>
.image-upload__empty {
  width: 120px;
  height: 120px;
  border: 1px dashed #dcdfe6;
  border-radius: 6px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #909399;
  cursor: pointer;
  transition: border-color 0.3s;
}
.image-upload__empty:hover {
  border-color: #409EFF;
  color: #409EFF;
}
.image-upload__preview {
  width: 120px;
  height: 120px;
  border-radius: 6px;
  overflow: hidden;
  position: relative;
  border: 1px solid #dcdfe6;
}
.image-upload__img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.image-upload__overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  color: #fff;
  opacity: 0;
  transition: opacity 0.3s;
  cursor: pointer;
  font-size: 12px;
}
.image-upload__preview:hover .image-upload__overlay {
  opacity: 1;
}
.image-upload__delete {
  position: absolute;
  top: 4px;
  right: 4px;
  background: rgba(0, 0, 0, 0.6);
  color: #fff;
  border-radius: 50%;
  cursor: pointer;
  padding: 2px;
}
</style>
