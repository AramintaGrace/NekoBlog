<template>
  <div class="space-y-4">
    <div class="flex items-center gap-2 flex-wrap">
      <el-input v-model="form.name" placeholder="分类名称" size="default" style="width:180px" />
      <el-input v-model="form.code" placeholder="分类代码" size="default" style="width:150px" />
      <el-input v-model="form.description" placeholder="描述" size="default" style="width:200px" />
      <el-input-number v-model="form.sortOrder" :min="0" size="default" style="width:100px" />
      <el-select v-model="form.status" size="default" style="width:100px"><el-option label="启用" :value="1" /><el-option label="禁用" :value="0" /></el-select>
      <el-button type="primary" @click="save" :disabled="!form.name">{{ editingId ? '更新' : '新增' }}</el-button>
      <el-button v-if="editingId" @click="reset">取消</el-button>
    </div>
    <el-table :data="list" stripe size="default">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="名称" width="150" />
      <el-table-column prop="code" label="代码" width="150" />
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="sortOrder" label="排序" width="70" />
      <el-table-column label="状态" width="80"><template #default="{row}"><el-tag :type="row.status===1?'success':'info'" size="small">{{ row.status===1?'启用':'禁用' }}</el-tag></template></el-table-column>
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

const list = ref([])
const form = ref({ name: '', code: '', description: '', sortOrder: 0, status: 1 })
const editingId = ref(null)

onMounted(load)

async function load() {
  try { const r = await api.get('/navigation-categories'); if (r.data?.code===200) list.value = r.data.data||[] } catch {}
}

function edit(row) { Object.assign(form.value, row); editingId.value = row.id }
function reset() { form.value = { name: '', code: '', description: '', sortOrder: 0, status: 1 }; editingId.value = null }

async function save() {
  try {
    if (editingId.value) await api.put(`/navigation-categories/${editingId.value}`, form.value)
    else await api.post('/navigation-categories', form.value)
    ElMessage.success('保存成功'); reset(); await load()
  } catch { ElMessage.error('保存失败') }
}

async function del(id) {
  try { await api.delete(`/navigation-categories/${id}`); ElMessage.success('已删除'); await load() } catch { ElMessage.error('删除失败') }
}
</script>
