<template>
  <div class="page-container">
    <el-card shadow="never">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span style="font-size:15px;font-weight:600;">通知配置</span>
          <el-button type="primary" :loading="submitting" @click="handleSave">保存配置</el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="channelList" border stripe>
        <el-table-column prop="type" label="通知类型" width="140">
          <template #default="{ row }">
            <el-tag>{{ row.typeName || row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="短信通知" width="100" align="center">
          <template #default="{ row }">
            <el-switch v-model="row.smsEnabled" :active-value="true" :inactive-value="false" />
          </template>
        </el-table-column>
        <el-table-column label="微信通知" width="100" align="center">
          <template #default="{ row }">
            <el-switch v-model="row.wechatEnabled" :active-value="true" :inactive-value="false" />
          </template>
        </el-table-column>
        <el-table-column label="邮件通知" width="100" align="center">
          <template #default="{ row }">
            <el-switch v-model="row.emailEnabled" :active-value="true" :inactive-value="false" />
          </template>
        </el-table-column>
        <el-table-column prop="description" label="说明" min-width="200" show-overflow-tooltip />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted,onActivated } from 'vue'
import { ElMessage } from 'element-plus'
import { getNotificationConfigList, updateNotificationConfig } from '@/api/system'

const loading = ref(false)
const submitting = ref(false)
const channelList = ref([])

const typeNames = {
  order_created: '订单创建',
  order_paid: '订单支付',
  order_shipped: '订单发货',
  order_completed: '订单完成',
  refund_created: '退款申请',
  refund_completed: '退款完成',
  withdraw_approved: '提现通过',
  withdraw_rejected: '提现拒绝'
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getNotificationConfigList()
    const data = res.data || []
    channelList.value = data.map(item => ({
      ...item,
      typeName: typeNames[item.type] || item.type,
      smsEnabled: item.smsEnabled ?? false,
      wechatEnabled: item.wechatEnabled ?? false,
      emailEnabled: item.emailEnabled ?? false
    }))
  } catch {} finally { loading.value = false }
}

async function handleSave() {
  submitting.value = true
  try {
    await updateNotificationConfig(channelList.value)
    ElMessage.success('通知配置保存成功')
  } catch {} finally { submitting.value = false }
}

onMounted(fetchList)
onActivated(fetchList)
</script>
