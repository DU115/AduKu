<template>
  <div>
    <el-card>
      <template #header><span>订单管理</span></template>
      <el-form :inline="true" :model="queryParams" style="margin-bottom:16px">
        <el-form-item label="订单号">
          <el-input v-model="queryParams.orderNo" placeholder="请输入" clearable @keyup.enter="fetchList" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width:120px">
            <el-option label="待付款" :value="0" />
            <el-option label="待发货" :value="1" />
            <el-option label="待收货" :value="2" />
            <el-option label="待评价" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="5" />
            <el-option label="退款中" :value="6" />
            <el-option label="已退款" :value="7" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchList">搜索</el-button>
          <el-button @click="queryParams.pageNum=1;queryParams.status=null;queryParams.orderNo=null;fetchList()">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column prop="receiverName" label="收货人" width="120" />
        <el-table-column prop="totalPrice" label="订单金额" width="100" align="right">
          <template #default="{ row }"><span style="color:#f56c6c">¥{{ row.totalPrice }}</span></template>
        </el-table-column>
        <el-table-column prop="payPrice" label="实付金额" width="100" align="right">
          <template #default="{ row }">¥{{ row.payPrice }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="payType" label="支付方式" width="100" align="center" />
        <el-table-column prop="createTime" label="下单时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleDetail(row)">详情</el-button>
            <el-button v-if="row.status===1" type="success" link size="small" @click="handleDeliver(row)">发货</el-button>
            <el-button v-if="row.status===6" type="warning" link size="small" @click="handleRefund(row)">退款审核</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="display:flex;justify-content:flex-end;margin-top:16px">
        <el-pagination v-model:current-page="queryParams.pageNum" v-model:page-size="queryParams.pageSize" :page-sizes="[10,20,50]" :total="total" layout="total, sizes, prev, pager, next" @size-change="fetchList" @current-change="fetchList" />
      </div>
    </el-card>

    <!-- 订单详情抽屉 -->
    <el-drawer v-model="detailVisible" title="订单详情" size="600px">
      <el-descriptions :column="1" border v-if="detail">
        <el-descriptions-item label="订单号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态"><el-tag :type="statusTag(detail.status)">{{ statusText(detail.status) }}</el-tag></el-descriptions-item>
        <el-descriptions-item label="收货人">{{ detail.receiverName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detail.receiverPhone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址">{{ detail.receiverAddress }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">¥{{ detail.totalPrice }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">¥{{ detail.payPrice }}</el-descriptions-item>
        <el-descriptions-item label="运费">¥{{ detail.freightPrice || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="优惠券抵扣">¥{{ detail.couponPrice || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="积分抵扣">¥{{ detail.integralPrice || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ detail.payType }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detail.remark || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>

    <!-- 发货对话框 -->
    <el-dialog v-model="deliverVisible" title="订单发货" width="500px">
      <el-form ref="deliverFormRef" :model="deliverForm" :rules="deliverRules" label-width="80px">
        <el-form-item label="物流公司" prop="logisticsCompany">
          <el-input v-model="deliverForm.logisticsCompany" placeholder="如：顺丰速运" />
        </el-form-item>
        <el-form-item label="物流单号" prop="logisticsNo">
          <el-input v-model="deliverForm.logisticsNo" placeholder="请输入物流单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="deliverVisible=false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitDeliver">确认发货</el-button>
      </template>
    </el-dialog>

    <!-- 退款审核对话框 -->
    <el-dialog v-model="refundVisible" title="退款审核" width="400px">
      <el-form label-width="80px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="refundAction">
            <el-radio value="approve">同意退款</el-radio>
            <el-radio value="reject">拒绝退款</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核备注">
          <el-input v-model="refundRemark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="refundVisible=false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitRefund">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted,onActivated } from 'vue'
import { ElMessage } from 'element-plus'
import { getOrderList, getOrderById, deliverOrder, auditRefund } from '@/api/order'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const queryParams = reactive({ pageNum: 1, pageSize: 10, orderNo: null, status: null })

const detailVisible = ref(false)
const detail = ref(null)
const deliverVisible = ref(false)
const deliverId = ref(null)
const deliverFormRef = ref(null)
const deliverForm = reactive({ logisticsCompany: '', logisticsNo: '' })
const deliverRules = { logisticsCompany: [{ required: true, message: '请输入物流公司', trigger: 'blur' }], logisticsNo: [{ required: true, message: '请输入物流单号', trigger: 'blur' }] }

const refundVisible = ref(false)
const refundId = ref(null)
const refundAction = ref('approve')
const refundRemark = ref('')
const submitting = ref(false)

const statusText = (s) => ({ 0:'待付款', 1:'待发货', 2:'待收货', 3:'待评价', 4:'已完成', 5:'已取消', 6:'退款中', 7:'已退款' }[s] || '未知')
const statusTag = (s) => ({ 0:'warning', 1:'primary', 2:'', 3:'info', 4:'success', 5:'info', 6:'danger', 7:'danger' }[s] || 'info')

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getOrderList(queryParams)
    list.value = res.data?.records || res.data || []
    total.value = res.data?.total || (Array.isArray(res.data) ? res.data.length : 0)
  } catch(e) { console.error(e) } finally { loading.value = false }
}

const handleDetail = async (row) => {
  try { const res = await getOrderById(row.id); detail.value = res.data; detailVisible.value = true } catch(e){ console.error(e) }
}

const handleDeliver = (row) => { deliverId.value = row.id; Object.assign(deliverForm, { logisticsCompany: '', logisticsNo: '' }); deliverVisible.value = true }
const submitDeliver = async () => {
  if (!deliverFormRef.value) return
  await deliverFormRef.value.validate(async (v) => {
    if (!v) return
    submitting.value = true
    try { await deliverOrder(deliverId.value, deliverForm); ElMessage.success('发货成功'); deliverVisible.value = false; fetchList() } catch(e){ console.error(e) } finally { submitting.value = false }
  })
}

const handleRefund = (row) => { refundId.value = row.id; refundAction.value = 'approve'; refundRemark.value = ''; refundVisible.value = true }
const submitRefund = async () => {
  submitting.value = true
  try { await auditRefund(refundId.value, { agree: refundAction.value === 'approve', remark: refundRemark.value }); ElMessage.success('审核成功'); refundVisible.value = false; fetchList() } catch(e){ console.error(e) } finally { submitting.value = false }
}

onMounted(fetchList)
onActivated(fetchList)
</script>