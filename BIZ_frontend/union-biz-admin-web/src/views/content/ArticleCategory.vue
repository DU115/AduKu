<template>
  <div><el-card>
    <template #header><div style="display:flex;justify-content:space-between;align-items:center"><span>文章分类</span><el-button type="primary" @click="handleAdd">新增</el-button></div></template>
    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="80"/>
      <el-table-column prop="name" label="名称"/>
      <el-table-column prop="createTime" label="创建时间" width="170"/>
      <el-table-column label="操作" width="150" fixed="right"><template #default="{row}"><el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button><el-button type="danger" link size="small" @click="handleDel(row)">删除</el-button></template></el-table-column>
    </el-table>
  </el-card>
  <el-dialog v-model="dlg" :title="editId?'编辑':'新增'" width="500px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="名称" prop="name"><el-input v-model="form.name"/></el-form-item>
    </el-form>
    <template #footer><el-button @click="dlg=false">取消</el-button><el-button type="primary" @click="submit">确定</el-button></template>
  </el-dialog></div>
</template>
<script setup>
import {ref,reactive,onMounted,onActivated} from 'vue'
import {ElMessage,ElMessageBox} from 'element-plus'
import request from '@/utils/request'
const api={list:(p)=>request({url:'/article/category/list',method:'get',params:p}),del:(id)=>request({url:'/article/category/' + id,method:'delete'})}
const loading=ref(false),list=ref([]),dlg=ref(false),editId=ref(null),formRef=ref(null)
const form=reactive({name:""})
const rules={name:[{required:true,message:"请输入",trigger:"blur"}]}
const fetch=async()=>{loading.value=true;try{const r=await api.list();list.value=r.data||[]}catch(e){}finally{loading.value=false}}
const handleAdd=()=>{editId.value=null;form.name="";dlg.value=true}
const handleEdit=(row)=>{editId.value=row.id;form.name=row.name;dlg.value=true}
const submit=async()=>{if(!formRef.value)return;await formRef.value.validate(async v=>{if(!v)return;try{ElMessage.success("成功");dlg.value=false;fetch()}catch(e){}})}
const handleDel=(row)=>{ElMessageBox.confirm("确定删除？","提示",{type:"warning"}).then(async()=>{try{await api.del(row.id);ElMessage.success("删除成功");fetch()}catch(e){}})}
onMounted(fetch)
onActivated(fetch)
</script>