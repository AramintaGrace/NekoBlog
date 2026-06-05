<template>
  <div class="space-y-4">
    <div class="flex items-center gap-2 flex-wrap">
      <el-input v-model="form.name" placeholder="分类名" size="default" style="width:150px" />
      <el-input v-model="form.code" placeholder="分类代码" size="default" style="width:150px" />
      <el-input-number v-model="form.sortOrder" :min="0" size="default" style="width:100px" placeholder="排序" />
      <el-button type="primary" @click="save" :disabled="!form.name||!form.code">{{ editingId?'更新':'新增' }}</el-button>
      <el-button v-if="editingId" @click="reset">取消</el-button>
    </div>
    <el-table :data="list" stripe size="default">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="名称" width="140" />
      <el-table-column prop="code" label="代码" width="140" />
      <el-table-column prop="sortOrder" label="排序" width="70" />
      <el-table-column label="操作" width="140">
        <template #default="{row}">
          <el-button size="small" text @click="edit(row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="del(row.id)"><template #reference><el-button size="small" text type="danger">删除</el-button></template></el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/utils/api'
import { ElMessage } from 'element-plus'

const props = defineProps({ apiPrefix: { type: String, required: true } })
const list = ref([])
const form = ref({ name:'', code:'', sortOrder:0 })
const editingId = ref(null)

onMounted(load)
async function load() { try { const r=await api.get(props.apiPrefix); if(r.data?.code===200) list.value=r.data.data||[] } catch{} }
function edit(r){ Object.assign(form.value, r); editingId.value=r.id }
function reset(){ form.value={name:'',code:'',sortOrder:0}; editingId.value=null }
async function save(){
  try{
    if(editingId.value) await api.put(`${props.apiPrefix}/${editingId.value}`,form.value)
    else await api.post(props.apiPrefix,form.value)
    ElMessage.success('保存成功'); reset(); await load()
  }catch{ElMessage.error('失败')}
}
async function del(id){ try{await api.delete(`${props.apiPrefix}/${id}`); ElMessage.success('已删除'); await load()}catch{ElMessage.error('失败')} }
</script>
