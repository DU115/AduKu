<template>
  <div class="page-container">
    <el-row :gutter="20">
      <!-- 左侧：主题配置 -->
      <el-col :span="16">
        <el-card shadow="never">
          <template #header>
            <div style="display:flex;justify-content:space-between;align-items:center">
              <span style="font-size:15px;font-weight:600;">主题配置</span>
              <el-button type="primary" :loading="submitting" @click="handleSave">保存配置</el-button>
            </div>
          </template>

          <el-form v-loading="loading" :model="themeForm" label-width="120px">
            <el-divider content-position="left">主色调</el-divider>
            <el-form-item label="主色">
              <el-color-picker v-model="themeForm.primaryColor" show-alpha />
              <el-input v-model="themeForm.primaryColor" style="width:160px;margin-left:12px;" />
            </el-form-item>
            <el-form-item label="辅助色">
              <el-color-picker v-model="themeForm.secondaryColor" show-alpha />
              <el-input v-model="themeForm.secondaryColor" style="width:160px;margin-left:12px;" />
            </el-form-item>
            <el-form-item label="强调色">
              <el-color-picker v-model="themeForm.accentColor" show-alpha />
              <el-input v-model="themeForm.accentColor" style="width:160px;margin-left:12px;" />
            </el-form-item>

            <el-divider content-position="left">背景色</el-divider>
            <el-form-item label="页面背景">
              <el-color-picker v-model="themeForm.bgColor" />
              <el-input v-model="themeForm.bgColor" style="width:160px;margin-left:12px;" />
            </el-form-item>
            <el-form-item label="卡片背景">
              <el-color-picker v-model="themeForm.cardBgColor" />
              <el-input v-model="themeForm.cardBgColor" style="width:160px;margin-left:12px;" />
            </el-form-item>

            <el-divider content-position="left">文字色</el-divider>
            <el-form-item label="主文字色">
              <el-color-picker v-model="themeForm.textPrimary" />
              <el-input v-model="themeForm.textPrimary" style="width:160px;margin-left:12px;" />
            </el-form-item>
            <el-form-item label="辅助文字色">
              <el-color-picker v-model="themeForm.textSecondary" />
              <el-input v-model="themeForm.textSecondary" style="width:160px;margin-left:12px;" />
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 右侧：预设主题 -->
      <el-col :span="8">
        <el-card shadow="never">
          <template #header>
            <span style="font-size:15px;font-weight:600;">预设主题</span>
          </template>

          <div class="preset-list">
            <div
              v-for="preset in presets"
              :key="preset.name"
              class="preset-item"
              :class="{ active: activePreset === preset.name }"
              @click="applyPreset(preset)"
            >
              <div class="preset-colors">
                <span class="color-dot" :style="{ background: preset.primaryColor }"></span>
                <span class="color-dot" :style="{ background: preset.secondaryColor }"></span>
                <span class="color-dot" :style="{ background: preset.accentColor }"></span>
              </div>
              <div class="preset-name">{{ preset.name }}</div>
            </div>
          </div>
        </el-card>

        <!-- 预览 -->
        <el-card shadow="never" style="margin-top:20px;">
          <template #header>
            <span style="font-size:15px;font-weight:600;">效果预览</span>
          </template>
          <div class="preview-box" :style="{ background: themeForm.bgColor }">
            <div class="preview-card" :style="{ background: themeForm.cardBgColor, borderLeft: `4px solid ${themeForm.primaryColor}` }">
              <div class="preview-title" :style="{ color: themeForm.textPrimary }">商品名称</div>
              <div class="preview-desc" :style="{ color: themeForm.textSecondary }">商品描述信息</div>
              <div class="preview-price" :style="{ color: themeForm.primaryColor }">¥99.00</div>
              <el-button size="small" :color="themeForm.primaryColor" style="color:#fff;">立即购买</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted,onActivated } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const activePreset = ref('')

const themeForm = reactive({
  primaryColor: '#409EFF',
  secondaryColor: '#67C23A',
  accentColor: '#E6A23C',
  bgColor: '#f5f7fa',
  cardBgColor: '#ffffff',
  textPrimary: '#303133',
  textSecondary: '#909399'
})

const presets = [
  {
    name: '默认蓝',
    primaryColor: '#409EFF',
    secondaryColor: '#67C23A',
    accentColor: '#E6A23C',
    bgColor: '#f5f7fa',
    cardBgColor: '#ffffff',
    textPrimary: '#303133',
    textSecondary: '#909399'
  },
  {
    name: '活力橙',
    primaryColor: '#ff6b35',
    secondaryColor: '#ff8c5a',
    accentColor: '#FFD93D',
    bgColor: '#fff8f5',
    cardBgColor: '#ffffff',
    textPrimary: '#333333',
    textSecondary: '#999999'
  },
  {
    name: '清新绿',
    primaryColor: '#00b894',
    secondaryColor: '#00cec9',
    accentColor: '#fdcb6e',
    bgColor: '#f0fff4',
    cardBgColor: '#ffffff',
    textPrimary: '#2d3436',
    textSecondary: '#636e72'
  },
  {
    name: '优雅紫',
    primaryColor: '#6c5ce7',
    secondaryColor: '#a29bfe',
    accentColor: '#fd79a8',
    bgColor: '#f8f7ff',
    cardBgColor: '#ffffff',
    textPrimary: '#2d3436',
    textSecondary: '#636e72'
  },
  {
    name: '商务黑',
    primaryColor: '#2d3436',
    secondaryColor: '#636e72',
    accentColor: '#e17055',
    bgColor: '#f5f6fa',
    cardBgColor: '#ffffff',
    textPrimary: '#2d3436',
    textSecondary: '#636e72'
  }
]

function applyPreset(preset) {
  activePreset.value = preset.name
  Object.assign(themeForm, {
    primaryColor: preset.primaryColor,
    secondaryColor: preset.secondaryColor,
    accentColor: preset.accentColor,
    bgColor: preset.bgColor,
    cardBgColor: preset.cardBgColor,
    textPrimary: preset.textPrimary,
    textSecondary: preset.textSecondary
  })
}

async function fetchCurrent() {
  loading.value = true
  try {
    const res = await request({ url: '/theme/current', method: 'get' })
    if (res.data) {
      Object.assign(themeForm, res.data)
    }
  } catch {} finally { loading.value = false }
}

async function handleSave() {
  submitting.value = true
  try {
    await request({ url: '/theme/update', method: 'put', data: themeForm })
    ElMessage.success('主题配置保存成功')
  } catch {} finally { submitting.value = false }
}

onMounted(fetchCurrent)
onActivated(fetchCurrent)
</script>

<style scoped>
.preset-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.preset-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border: 2px solid #ebeef5;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}
.preset-item:hover {
  border-color: #c0c4cc;
}
.preset-item.active {
  border-color: #409EFF;
  background: #ecf5ff;
}
.preset-colors {
  display: flex;
  gap: 6px;
}
.color-dot {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  border: 2px solid rgba(255,255,255,0.5);
  box-shadow: 0 1px 3px rgba(0,0,0,0.2);
}
.preset-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}
.preview-box {
  padding: 16px;
  border-radius: 8px;
  min-height: 150px;
}
.preview-card {
  padding: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}
.preview-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
}
.preview-desc {
  font-size: 12px;
  margin-bottom: 8px;
}
.preview-price {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 12px;
}
</style>
