<template>
  <div class="page-container">
    <el-card shadow="never">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span style="font-size:15px;font-weight:600;">系统配置</span>
          <el-button type="primary" :loading="submitting" @click="handleSave">保存配置</el-button>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="基础配置" name="basic">
          <el-form v-loading="loading" :model="configForm" label-width="120px" style="max-width: 600px;">
            <el-form-item label="站点名称">
              <el-input v-model="configForm.siteName" placeholder="请输入站点名称" />
            </el-form-item>
            <el-form-item label="站点描述">
              <el-input v-model="configForm.siteDescription" type="textarea" :rows="2" placeholder="请输入站点描述" />
            </el-form-item>
            <el-form-item label="联系电话">
              <el-input v-model="configForm.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
            <el-form-item label="联系邮箱">
              <el-input v-model="configForm.contactEmail" placeholder="请输入联系邮箱" />
            </el-form-item>
            <el-form-item logo="站点Logo">
              <el-input v-model="configForm.siteLogo" placeholder="请输入Logo URL" />
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="交易配置" name="trade">
          <el-form v-loading="loading" :model="configForm" label-width="160px" style="max-width: 600px;">
            <el-form-item label="自动取消时间（分钟）">
              <el-input-number v-model="configForm.orderAutoCancelMinutes" :min="1" :max="1440" />
              <span style="margin-left:8px;color:#909399;font-size:12px;">未支付订单超时自动取消</span>
            </el-form-item>
            <el-form-item label="自动确认收货（天）">
              <el-input-number v-model="configForm.orderAutoConfirmDays" :min="1" :max="30" />
              <span style="margin-left:8px;color:#909399;font-size:12px;">发货后自动确认收货天数</span>
            </el-form-item>
            <el-form-item label="免费配送门槛（元）">
              <el-input-number v-model="configForm.freeShippingAmount" :min="0" :precision="2" />
            </el-form-item>
            <el-form-item label="积分抵扣比例">
              <el-input-number v-model="configForm.integralToMoneyRate" :min="1" :max="1000" />
              <span style="margin-left:8px;color:#909399;font-size:12px;">多少积分抵扣1元</span>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="分销配置" name="distribution">
          <el-form v-loading="loading" :model="configForm" label-width="160px" style="max-width: 600px;">
            <el-form-item label="启用分销">
              <el-switch v-model="configForm.distributionEnabled" :active-value="1" :inactive-value="0" />
            </el-form-item>
            <el-form-item label="一级佣金比例（%）">
              <el-input-number v-model="configForm.firstCommissionRate" :min="0" :max="100" :precision="1" />
            </el-form-item>
            <el-form-item label="二级佣金比例（%）">
              <el-input-number v-model="configForm.secondCommissionRate" :min="0" :max="100" :precision="1" />
            </el-form-item>
            <el-form-item label="最低提现金额（元）">
              <el-input-number v-model="configForm.minWithdrawAmount" :min="0" :precision="2" />
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted,onActivated } from 'vue'
import { ElMessage } from 'element-plus'
import { getConfigList, batchUpdateConfig } from '@/api/system'

const loading = ref(false)
const submitting = ref(false)
const activeTab = ref('basic')
const allConfigs = ref({})

const configForm = reactive({
  // 基础
  siteName: '', siteDescription: '', contactPhone: '', contactEmail: '', siteLogo: '',
  // 交易
  orderAutoCancelMinutes: 30, orderAutoConfirmDays: 7, freeShippingAmount: 99, integralToMoneyRate: 100,
  // 分销
  distributionEnabled: 0, firstCommissionRate: 10, secondCommissionRate: 5, minWithdrawAmount: 100
})

async function fetchConfig() {
  loading.value = true
  try {
    const res = await getConfigList()
    const data = res.data || {}
    allConfigs.value = data
    // 将后端配置映射到表单
    Object.keys(configForm).forEach(key => {
      if (data[key] !== undefined) {
        configForm[key] = isNaN(Number(data[key])) ? data[key] : Number(data[key])
      }
    })
  } catch {} finally { loading.value = false }
}

function handleTabChange() {
  // tab 切换时无需额外操作，数据已在 configForm 中
}

async function handleSave() {
  submitting.value = true
  try {
    await batchUpdateConfig(configForm)
    ElMessage.success('配置保存成功')
  } catch {} finally { submitting.value = false }
}

onMounted(fetchConfig)
onActivated(fetchConfig)
</script>
