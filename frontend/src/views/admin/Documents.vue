<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h2 class="text-xl font-bold dark:text-white">文档管理</h2>
      <el-button type="primary" @click="$router.push('/admin/documents/edit')">新建文档</el-button>
    </div>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="文档列表" name="list">
        <div class="flex items-center gap-3 mb-3 flex-wrap">
          <el-input v-model="filters.keyword" placeholder="搜索..." clearable size="default" style="width:200px" @keyup.enter="load" />
          <el-select v-model="filters.categoryId" placeholder="全部分类" clearable size="default" style="width:150px" @change="load">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
          <el-button @click="load">查询</el-button>
          <div v-if="selectedIds.length > 0" class="flex items-center gap-2 ml-auto">
            <span class="text-sm text-gray-500 dark:text-gray-400">已选 {{ selectedIds.length }} 项</span>
            <el-button size="small" type="danger" @click="batchDelete">批量删除</el-button>
          </div>
        </div>
        <el-table :data="list" v-loading="loading" @selection-change="onSelect" stripe size="default">
          <el-table-column type="selection" width="40" />
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column label="标题" min-width="220"><template #default="{row}"><span class="dark:text-gray-200">{{ row.title }}</span></template></el-table-column>
          <el-table-column label="分类" width="120"><template #default="{row}">{{ catName(row.categoryId) }}</template></el-table-column>
          <el-table-column prop="viewCount" label="浏览" width="70" />
          <el-table-column prop="sortOrder" label="排序" width="60" />
          <el-table-column label="状态" width="80"><template #default="{row}"><el-tag :type="row.status===1?'success':'info'" size="small">{{ row.status===1?'已发布':'草稿' }}</el-tag></template></el-table-column>
          <el-table-column label="发布时间" width="110"><template #default="{row}">{{ fmt(row.publishedAt) }}</template></el-table-column>
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{row}">
              <el-button size="small" text @click="$router.push(`/admin/documents/edit/${row.id}`)">编辑</el-button>
              <el-popconfirm title="确定删除？" @confirm="del(row.id)"><template #reference><el-button size="small" text type="danger">删除</el-button></template></el-popconfirm>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination v-model:current-page="page" :total="total" :page-size="size" layout="prev,pager,next,total" @current-change="load" class="mt-4" style="justify-content:flex-end" />
      </el-tab-pane>
      <el-tab-pane label="文档分类" name="categories">
        <DocCategoryManager />
      </el-tab-pane>
      <el-tab-pane label="文档标签" name="tags">
        <GenericTagManager api-prefix="/document-tags" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/utils/api'
import { ElMessage } from 'element-plus'
import DocCategoryManager from '@/components/admin/DocCategoryManager.vue'
import GenericTagManager from '@/components/admin/GenericTagManager.vue'

const activeTab = ref('list')
const list = ref([]); const loading = ref(false); const total = ref(0)
const page = ref(1); const size = ref(15); const selectedIds = ref([])
const filters = ref({ keyword: '', categoryId: null })
const categories = ref([])

onMounted(async () => {
  try { const r = await api.get('/doc-categories'); if (r.data?.code===200) categories.value = r.data.data||[] } catch {}
  await load()
})

async function load() {
  loading.value = true
  try {
    const p = { current: page.value, size: size.value, keyword: filters.value.keyword||undefined, categoryId: filters.value.categoryId||undefined }
    const r = await api.get('/documents', { params: p })
    if (r.data?.code===200) { list.value = r.data.data.records||[]; total.value = r.data.data.total||0 }
  } catch { ElMessage.error('加载失败') }
  loading.value = false
}

function catName(id) { const c = categories.value.find(x=>x.id===id); return c?.name||'-' }
function onSelect(rows) { selectedIds.value = rows.map(r=>r.id) }
async function batchDelete() {
  try { await api.delete('/documents/batch',{data:{ids:selectedIds.value}}); ElMessage.success('已删除'); selectedIds.value=[]; await load() } catch { ElMessage.error('删除失败') }
}
async function del(id) { try { await api.delete(`/documents/${id}`); ElMessage.success('已删除'); await load() } catch { ElMessage.error('失败') } }
function fmt(d){if(!d)return'';return new Date(d).toLocaleDateString('zh-CN')}
</script>
