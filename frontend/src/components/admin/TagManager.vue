<template>
  <div class="space-y-4">
    <div class="flex items-center gap-2">
      <el-input v-model="form.name" placeholder="标签名" size="default" style="width:200px" />
      <el-color-picker v-model="form.color" size="default" />
      <el-button type="primary" @click="save" :disabled="!form.name">{{ editingId ? '更新' : '新增' }}</el-button>
      <el-button v-if="editingId" @click="reset">取消</el-button>
    </div>
    <el-table :data="tags" stripe size="default">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="名称" />
      <el-table-column label="颜色" width="80"><template #default="{row}"><div :style="{width:'24px',height:'24px',borderRadius:'4px',backgroundColor:row.color,border:'1px solid #ddd'}" /></template></el-table-column>
      <el-table-column prop="articleCount" label="文章数" width="80" />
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

const tags = ref([])
const form = ref({ name: '', color: '#409EFF' })
const editingId = ref(null)

onMounted(load)

async function load() {
  try { const r = await api.get('/tags'); if (r.data?.code===200) tags.value = r.data.data||[] } catch {}
}

function edit(row) { Object.assign(form.value, { name: row.name, color: row.color }); editingId.value = row.id }
function reset() { form.value = { name: '', color: '#409EFF' }; editingId.value = null }

async function save() {
  try {
    if (editingId.value) await api.put(`/tags/${editingId.value}`, form.value)
    else await api.post('/tags', form.value)
    ElMessage.success('保存成功'); reset(); await load()
  } catch { ElMessage.error('保存失败') }
}

async function del(id) {
  try { await api.delete(`/tags/${id}`); ElMessage.success('已删除'); await load() } catch { ElMessage.error('删除失败') }
}
</script>
