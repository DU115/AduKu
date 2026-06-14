<template>
  <div><el-card>
    <template #header><div style="display:flex;justify-content:space-between;align-items:center"><span>保障服务管理</span><el-button type="primary" @click="handleAdd">新增</el-button></div></template>
    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="服务名称" />
      <el-table-column prop="description" label="服务说明" min-width="200" show-overflow-tooltip />
      <el-table-column label="状态" width="80" align="center"><template #default="{row}"><el-tag :type="row.status===1?'success':'info'" size="small">{{row.status===1?'启用':'禁用'}}</el-tag></template></el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column label="操作" width="150" fixed="right"><template #default="{row}"><el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button><el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button></template></el-table-column>
    </el-table>
  </el-card>
  <el-dialog v-model="dlg" :title="editId?'编辑':'新增'" width="500px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
      <el-form-item label="服务名称" prop="name"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="服务说明"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
      <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
    </el-form>
    <template #footer><el-button @click="dlg=false">取消</el-button><el-button type="primary" :loading="sub" @click="submit">确定</el-button></template>
  </el-dialog></div>
</template>
<script setup>
import {ref,reactive,computed,onMounted,onActivated} from 'vue'
import {ElMessage,ElMessageBox} from 'element-plus'
import request from '@/utils/request'
const api={list:p=>request({url:'/product/guarantee/list',method:'get',params:p}),create:d=>request({url:'/product/guarantee',method:'post',data:d}),update:(id,d)=>request({url:'/product/guarantee/'+id,method:'put',data:d}),del:id=>request({url:'/product/guarantee/'+id,method:'delete'})}
const loading=ref(false),list=ref([]),dlg=ref(false),sub=ref(false),editId=ref(null),formRef=ref(null)
const form=reactive({name:'',description:'',status:1})
const rules={name:[{required:true,message:'请输入',trigger:'blur'}]}
const fetch=async()=>{loading.value=true;try{const r=await api.list();list.value=r.data||[]}catch(e){}finally{loading.value=false}}
const handleAdd=()=>{editId.value=null;Object.assign(form,{name:'',description:'',status:1});dlg.value=true}
const handleEdit=row=>{editId.value=row.id;Object.assign(form,{name:row.name,description:row.description,status:row.status});dlg.value=true}
const submit=async()=>{if(!formRef.value)return;await formRef.value.validate(async v=>{if(!v)return;sub.value=true;try{if(editId.value)await api.update(editId.value,form);else await api.create(form);ElMessage.success('成功');dlg.value=false;fetch()}catch(e){}finally{sub.value=false}})}
const handleDelete=row=>{ElMessageBox.confirm('确定删除？','提示',{type:'warning'}).then(async()=>{try{await api.del(row.id);ElMessage.success('删除成功');fetch()}catch(e){}})}
onMounted(fetch)
onActivated(fetch)
</script>