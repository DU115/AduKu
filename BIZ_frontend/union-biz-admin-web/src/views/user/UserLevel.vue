<template>
  <div><el-card>
    <template #header><div style="display:flex;justify-content:space-between;align-items:center"><span>用户等级</span><el-button type="primary" @click="handleAdd">新增</el-button></div></template>
    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="80"/><el-table-column prop="name" label="等级名称"/>
      <el-table-column label="图标" width="80"><template #default="{row}"><el-image :src="row.icon" fit="cover" style="width:40px;height:40px" v-if="row.icon"/></template></el-table-column>
      <el-table-column prop="experience" label="经验值" width="100" align="center"/><el-table-column prop="discount" label="折扣" width="80" align="center"/>
      <el-table-column label="状态" width="80" align="center"><template #default="{row}"><el-tag :type="row.isShow===1?'success':'info'" size="small">{{row.isShow===1?'启用':'禁用'}}</el-tag></template></el-table-column>
      <el-table-column prop="sort" label="排序" width="80" align="center"/><el-table-column prop="createTime" label="创建时间" width="170"/>
      <el-table-column label="操作" width="150" fixed="right"><template #default="{row}"><el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button><el-button type="danger" link size="small" @click="handleDel(row)">删除</el-button></template></el-table-column>
    </el-table>
  </el-card>
  <el-dialog v-model="dlg" :title="editId?'编辑':'新增'" width="500px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
      <el-form-item label="等级名称" prop="name"><el-input v-model="form.name"/></el-form-item>
      <el-form-item label="经验值"><el-input-number v-model="form.experience" :min="0"/></el-form-item>
      <el-form-item label="折扣"><el-input-number v-model="form.discount" :min="0" :max="1" :step="0.01" :precision="2"/></el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0"/></el-form-item>
      <el-form-item label="状态"><el-switch v-model="form.isShow" :active-value="1" :inactive-value="0"/></el-form-item>
    </el-form>
    <template #footer><el-button @click="dlg=false">取消</el-button><el-button type="primary" @click="submit">确定</el-button></template>
  </el-dialog></div>
</template>
<script setup>
import {ref,reactive,onMounted,onActivated} from 'vue'
import {ElMessage,ElMessageBox} from 'element-plus'
import {getLevelList,createLevel,updateLevel,deleteLevel} from '@/api/user'
const loading=ref(false),list=ref([]),dlg=ref(false),editId=ref(null),formRef=ref(null)
const form=reactive({name:'',experience:0,discount:1,sort:0,isShow:1})
const rules={name:[{required:true,message:'请输入',trigger:'blur'}]}
const fetch=async()=>{loading.value=true;try{const r=await getLevelList();list.value=r.data||[]}catch(e){}finally{loading.value=false}}
const handleAdd=()=>{editId.value=null;Object.assign(form,{name:'',experience:0,discount:1,sort:0,isShow:1});dlg.value=true}
const handleEdit=row=>{editId.value=row.id;Object.assign(form,{name:row.name,experience:row.experience,discount:row.discount,sort:row.sort,isShow:row.isShow});dlg.value=true}
const submit=async()=>{if(!formRef.value)return;await formRef.value.validate(async v=>{if(!v)return;try{if(editId.value)await updateLevel(editId.value,form);else await createLevel(form);ElMessage.success('成功');dlg.value=false;fetch()}catch(e){}})}
const handleDel=row=>{ElMessageBox.confirm('确定删除？','提示',{type:'warning'}).then(async()=>{try{await deleteLevel(row.id);ElMessage.success('删除成功');fetch()}catch(e){}})}
onMounted(fetch)
onActivated(fetch)
</script>