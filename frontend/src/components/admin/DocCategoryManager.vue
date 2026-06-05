<template>
  <div class="space-y-4">
    <div class="flex items-center gap-2 flex-wrap">
      <el-input v-model="form.name" placeholder="分类名称" size="default" style="width:150px" />
      <el-input v-model="form.code" placeholder="分类代码" size="default" style="width:130px" />
      <el-select v-model="form.parentId" placeholder="上级分类（可选）" clearable size="default" style="width:150px">
        <el-option v-for="c in flatList" :key="c.id" :label="c._label" :value="c.id" :disabled="c.id === editingId || isChildOf(c.id, editingId)" />
      </el-select>
      <el-input-number v-model="form.sortOrder" :min="0" size="default" style="width:100px" placeholder="排序" />
      <el-input v-model="form.description" placeholder="描述" size="default" style="width:160px" />
      <el-button type="primary" @click="save" :disabled="!form.name">{{ editingId ? '更新' : '新增' }}</el-button>
      <el-button v-if="editingId" @click="reset">取消</el-button>
    </div>
    <el-table :data="treeList" stripe size="default" row-key="id" default-expand-all>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="名称" width="220">
        <template #default="{row}">
          <span :style="{paddingLeft: (row._level||0)*24+'px'}">
            <span v-if="row._level>0" class="text-gray-300 mr-1">└</span>
            {{ row.name }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="code" label="代码" width="130" />
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="docCount" label="文档数" width="70" />
      <el-table-column prop="sortOrder" label="排序" width="60" />
      <el-table-column label="操作" width="150">
        <template #default="{row}">
          <el-button size="small" text @click="addChild(row)">子级</el-button>
          <el-button size="small" text @click="edit(row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="del(row.id)"><template #reference><el-button size="small" text type="danger">删除</el-button></template></el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/utils/api'
import { ElMessage } from 'element-plus'

const list = ref([])
const form = ref({ name: '', code: '', description: '', parentId: null, sortOrder: 0 })
const editingId = ref(null)

const flatList = computed(() => {
  const result = []
  function flatten(items, level) {
    for (const item of items) {
      result.push({ ...item, _label: '　'.repeat(level) + '└ ' + item.name })
      const children = list.value.filter(c => c.parentId === item.id)
      if (children.length) flatten(children, level + 1)
    }
  }
  const roots = list.value.filter(c => !c.parentId)
  flatten(roots, 0)
  return result
})

const treeList = computed(() => {
  const result = []
  function buildTree(parentId, level) {
    const children = list.value.filter(c => c.parentId === parentId).sort((a,b) => (a.sortOrder||0)-(b.sortOrder||0))
    for (const c of children) {
      result.push({ ...c, _level: level })
      buildTree(c.id, level + 1)
    }
  }
  buildTree(null, 0)
  return result
})

function isChildOf(targetId, parentId) {
  if (!parentId || !targetId) return false
  const children = list.value.filter(c => c.parentId === parentId)
  for (const c of children) {
    if (c.id === targetId) return true
    if (isChildOf(targetId, c.id)) return true
  }
  return false
}

onMounted(load)
async function load() {
  try { const r = await api.get('/doc-categories'); if (r.data?.code===200) list.value = r.data.data||[] } catch {}
}

function addChild(row) {
  form.value = { name: '', code: '', description: '', parentId: row.id, sortOrder: 0 }
  editingId.value = null
}

function edit(row) { Object.assign(form.value, { name:row.name, code:row.code, description:row.description, parentId:row.parentId, sortOrder:row.sortOrder }); editingId.value = row.id }
function reset() { form.value = { name: '', code: '', description: '', parentId: null, sortOrder: 0 }; editingId.value = null }

async function save() {
  try {
    if (editingId.value) await api.put(`/doc-categories/${editingId.value}`, form.value)
    else await api.post('/doc-categories', form.value)
    ElMessage.success('保存成功'); reset(); await load()
  } catch { ElMessage.error('保存失败') }
}

async function del(id) {
  try { await api.delete(`/doc-categories/${id}`); ElMessage.success('已删除'); await load() } catch { ElMessage.error('删除失败') }
}
</script>
