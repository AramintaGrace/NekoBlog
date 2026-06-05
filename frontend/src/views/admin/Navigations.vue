<template>
  <div class="space-y-4">
    <h2 class="text-xl font-bold dark:text-white">导航管理</h2>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="导航列表" name="list">
        <div class="flex items-center gap-3 mb-3 flex-wrap">
          <div v-if="selectedIds.length > 0" class="flex items-center gap-2">
            <span class="text-sm text-gray-500 dark:text-gray-400">已选 {{ selectedIds.length }} 项</span>
            <el-button size="small" type="danger" @click="batchDelete">批量删除</el-button>
          </div>
          <el-button type="primary" @click="openDialog()" class="ml-auto">新增导航</el-button>
        </div>
        <el-table :data="list" v-loading="loading" @selection-change="onSelect" stripe size="default">
          <el-table-column type="selection" width="40" />
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column label="名称" width="150"><template #default="{row}"><span class="dark:text-gray-200">{{ row.name }}</span></template></el-table-column>
          <el-table-column label="链接" min-width="200"><template #default="{row}"><a :href="row.url" target="_blank" class="text-blue-500 text-sm">{{ row.url }}</a></template></el-table-column>
          <el-table-column label="分类" width="120"><template #default="{row}">{{ catName(row.categoryId) }}</template></el-table-column>
          <el-table-column prop="sortOrder" label="排序" width="60" />
          <el-table-column label="状态" width="80"><template #default="{row}"><el-tag :type="row.status===1?'success':'info'" size="small">{{ row.status===1?'启用':'禁用' }}</el-tag></template></el-table-column>
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{row}">
              <el-button size="small" text @click="openDialog(row)">编辑</el-button>
              <el-popconfirm title="确定删除？" @confirm="del(row.id)"><template #reference><el-button size="small" text type="danger">删除</el-button></template></el-popconfirm>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="导航分类" name="categories">
        <NavCategoryManager />
      </el-tab-pane>
      <el-tab-pane label="导航标签" name="tags">
        <GenericTagManager api-prefix="/navigation-tags" />
      </el-tab-pane>
    </el-tabs>

    <!-- Dialog -->
    <el-dialog v-model="dialogVisible" :title="editingId?'编辑导航':'新增导航'" width="520px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="链接"><el-input v-model="form.url" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" /></el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" clearable placeholder="选择分类" style="width:100%">
            <el-option v-for="c in navCategories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="form.tagIds" multiple filterable clearable placeholder="选择标签" style="width:100%">
            <el-option v-for="t in navTags" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/utils/api'
import { ElMessage } from 'element-plus'
import NavCategoryManager from '@/components/admin/NavCategoryManager.vue'
import GenericTagManager from '@/components/admin/GenericTagManager.vue'

const activeTab = ref('list')
const list = ref([]); const loading = ref(false); const selectedIds = ref([])
const navCategories = ref([]); const navTags = ref([]); const dialogVisible = ref(false); const editingId = ref(null)
const form = ref({ name:'', url:'', description:'', categoryId:null, tagIds:[], sortOrder:0, status:1 })

onMounted(async () => {
  try {
    const [catRes, tagRes] = await Promise.all([api.get('/navigation-categories'), api.get('/navigation-tags')])
    if (catRes.data?.code===200) navCategories.value = catRes.data.data||[]
    if (tagRes.data?.code===200) navTags.value = tagRes.data.data||[]
  } catch {}
  await load()
})

async function load() {
  loading.value = true
  try { const r = await api.get('/navigations'); if (r.data?.code===200) list.value = r.data.data||[] } catch {}
  loading.value = false
}

function catName(id) { const c = navCategories.value.find(x=>x.id===id); return c?.name||'-' }
function onSelect(rows) { selectedIds.value = rows.map(r=>r.id) }

function openDialog(row) {
  if (row) {
    Object.assign(form.value, { ...row, tagIds: row._tagIds || [] })
    editingId.value = row.id
  } else {
    form.value = { name:'', url:'', description:'', categoryId:null, tagIds:[], sortOrder:0, status:1 }
    editingId.value = null
  }
  dialogVisible.value = true
}

async function save() {
  try {
    const data = { ...form.value, isExternal: 1 }
    if (editingId.value) await api.put(`/navigations/${editingId.value}`, data)
    else await api.post('/navigations', data)
    ElMessage.success('保存成功'); dialogVisible.value = false; await load()
  } catch { ElMessage.error('保存失败') }
}

async function batchDelete() {
  try { await api.delete('/navigations/batch',{data:{ids:selectedIds.value}}); ElMessage.success('已删除'); selectedIds.value=[]; await load() } catch { ElMessage.error('删除失败') }
}
async function del(id) { try { await api.delete(`/navigations/${id}`); ElMessage.success('已删除'); await load() } catch { ElMessage.error('失败') } }
</script>
