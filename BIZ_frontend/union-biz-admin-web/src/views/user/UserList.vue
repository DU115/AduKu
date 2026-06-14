<template>
  <div><el-card>
    <template #header><span>用户列表</span></template>
    <el-form :inline="true" :model="qp" style="margin-bottom:16px">
      <el-form-item label="手机号"><el-input v-model="qp.phone" placeholder="请输入" clearable /></el-form-item>
      <el-form-item label="昵称"><el-input v-model="qp.nickname" placeholder="请输入" clearable /></el-form-item>
      <el-form-item label="状态"><el-select v-model="qp.status" placeholder="全部" clearable style="width:100px"><el-option label="正常" :value="1"/><el-option label="禁用" :value="0"/></el-select></el-form-item>
      <el-form-item><el-button type="primary" @click="fetch">搜索</el-button><el-button @click="reset">重置</el-button></el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="list" border stripe @selection-change="sel=$event">
      <el-table-column type="selection" width="50"/>
      <el-table-column prop="id" label="ID" width="80"/>
      <el-table-column label="头像" width="80"><template #default="{row}"><el-avatar :src="row.avatar" :size="40" v-if="row.avatar"/><el-avatar :size="40" v-else/></template></el-table-column>
      <el-table-column prop="nickname" label="昵称" width="120"/>
      <el-table-column prop="phone" label="手机号" width="130"/>
      <el-table-column prop="balance" label="余额" width="100" align="right"><template #default="{row}">¥{{row.balance||'0.00'}}</template></el-table-column>
      <el-table-column prop="integral" label="积分" width="80" align="center"/>
      <el-table-column label="来源" width="80" align="center"><template #default="{row}">{{row.userType||'h5'}}</template></el-table-column>
      <el-table-column label="状态" width="80" align="center"><template #default="{row}"><el-tag :type="row.status===1?'success':'danger'" size="small">{{row.status===1?'正常':'禁用'}}</el-tag></template></el-table-column>
      <el-table-column prop="createTime" label="注册时间" width="170"/>
      <el-table-column label="操作" width="120" fixed="right"><template #default="{row}"><el-button type="primary" link size="small" @click="handleDetail(row)">详情</el-button><el-button :type="row.status===1?'danger':'success'" link size="small" @click="toggleStatus(row)">{{row.status===1?'禁用':'启用'}}</el-button></template></el-table-column>
    </el-table>
    <div style="display:flex;justify-content:flex-end;margin-top:16px"><el-pagination v-model:current-page="qp.pageNum" v-model:page-size="qp.pageSize" :page-sizes="[10,20,50]" :total="total" layout="total,sizes,prev,pager,next" @size-change="fetch" @current-change="fetch"/></div>
  </el-card>
  <el-drawer v-model="detailDlg" title="用户详情" size="500px">
    <el-descriptions :column="1" border v-if="detail">
      <el-descriptions-item label="ID">{{detail.id}}</el-descriptions-item>
      <el-descriptions-item label="昵称">{{detail.nickname}}</el-descriptions-item>
      <el-descriptions-item label="手机号">{{detail.phone}}</el-descriptions-item>
      <el-descriptions-item label="余额">¥{{detail.balance||'0.00'}}</el-descriptions-item>
      <el-descriptions-item label="积分">{{detail.integral||0}}</el-descriptions-item>
      <el-descriptions-item label="来源">{{detail.userType}}</el-descriptions-item>
      <el-descriptions-item label="状态"><el-tag :type="detail.status===1?'success':'danger'">{{detail.status===1?'正常':'禁用'}}</el-tag></el-descriptions-item>
      <el-descriptions-item label="注册时间">{{detail.createTime}}</el-descriptions-item>
    </el-descriptions>
  </el-drawer></div>
</template>
<script setup>
import {ref,reactive,onMounted,onActivated} from 'vue'
import {ElMessage} from 'element-plus'
import {getUserList,getUserById,updateUserStatus} from '@/api/user'
const loading=ref(false),list=ref([]),total=ref(0),detailDlg=ref(false),detail=ref(null),sel=ref([])
const qp=reactive({pageNum:1,pageSize:10,phone:'',nickname:'',status:null})
const fetch=async()=>{loading.value=true;try{const r=await getUserList(qp);list.value=r.data||[];total.value=r.data?.length||0}catch(e){}finally{loading.value=false}}
const reset=()=>{Object.assign(qp,{phone:'',nickname:'',status:null,pageNum:1});fetch()}
const handleDetail=async row=>{try{const r=await getUserById(row.id);detail.value=r.data;detailDlg.value=true}catch(e){}}
const toggleStatus=async row=>{try{await updateUserStatus(row.id,row.status===1?0:1);ElMessage.success('操作成功');fetch()}catch(e){}}
onMounted(fetch)
onActivated(fetch)
</script>