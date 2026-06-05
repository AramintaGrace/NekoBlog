<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h2 class="text-xl font-bold dark:text-white">文章管理</h2>
      <el-button type="primary" @click="$router.push('/admin/articles/edit')">新建文章</el-button>
    </div>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="文章列表" name="list">
        <div class="flex items-center gap-3 mb-3 flex-wrap">
          <el-input v-model="filters.keyword" placeholder="搜索标题..." clearable size="default" style="width:220px" @keyup.enter="load" />
          <el-select v-model="filters.category" placeholder="全部分类" clearable size="default" style="width:120px" @change="load">
            <el-option label="博客" value="BLOG" /><el-option label="项目" value="PROJECT" /><el-option label="文档" value="DOC" />
          </el-select>
          <el-select v-model="filters.status" placeholder="全部状态" clearable size="default" style="width:110px" @change="load">
            <el-option label="已发布" :value="1" /><el-option label="草稿" :value="0" />
          </el-select>
          <el-button @click="load">查询</el-button>
          <div v-if="selectedIds.length > 0" class="flex items-center gap-2 ml-auto flex-wrap">
            <span class="text-sm text-gray-500 dark:text-gray-400">已选 {{ selectedIds.length }} 项</span>
            <el-dropdown trigger="click" @command="batchCategory">
              <el-button size="small">修改分类 <el-icon class="el-icon--right"><ArrowDown /></el-icon></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="BLOG">博客</el-dropdown-item>
                  <el-dropdown-item command="PROJECT">项目</el-dropdown-item>
                  <el-dropdown-item command="DOC">文档</el-dropdown-item>
                  <el-dropdown-item command="">清除分类</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-dropdown trigger="click" @command="batchAddTag">
              <el-button size="small">添加标签 <el-icon class="el-icon--right"><ArrowDown /></el-icon></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-for="t in allTags" :key="t.id" :command="t.id">{{ t.name }}</el-dropdown-item>
                  <el-dropdown-item v-if="allTags.length===0" disabled>暂无标签</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button size="small" type="success" @click="batchStatus(1)">批量发布</el-button>
            <el-button size="small" @click="batchStatus(0)">批量草稿</el-button>
            <el-button size="small" type="danger" @click="batchDelete">批量删除</el-button>
          </div>
        </div>
        <el-table :data="list" v-loading="loading" @selection-change="onSelect" stripe size="default">
          <el-table-column type="selection" width="40" />
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column label="标题" min-width="200"><template #default="{row}"><span class="dark:text-gray-200">{{ row.title }}</span></template></el-table-column>
          <el-table-column label="分类" width="80"><template #default="{row}"><el-tag size="small">{{ catLabel(row.category) }}</el-tag></template></el-table-column>
          <el-table-column label="标签" width="160"><template #default="{row}"><el-tag v-for="t in (row._tags||[])" :key="t.id" size="small" :style="tagStyle(t)" class="mr-1">{{ t.name }}</el-tag></template></el-table-column>
          <el-table-column prop="isTop" label="置顶" width="60"><template #default="{row}"><el-tag v-if="row.isTop" type="danger" size="small">置顶</el-tag></template></el-table-column>
          <el-table-column prop="likeCount" label="❤" width="60" />
          <el-table-column prop="viewCount" label="👁" width="60" />
          <el-table-column label="状态" width="80"><template #default="{row}"><el-tag :type="row.status===1?'success':'info'" size="small">{{ row.status===1?'已发布':'草稿' }}</el-tag></template></el-table-column>
          <el-table-column label="发布时间" width="110"><template #default="{row}">{{ fmt(row.publishedAt) }}</template></el-table-column>
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{row}">
              <el-button size="small" text @click="$router.push(`/admin/articles/edit/${row.id}`)">编辑</el-button>
              <el-popconfirm title="确定删除？" @confirm="del(row.id)"><template #reference><el-button size="small" text type="danger">删除</el-button></template></el-popconfirm>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination v-model:current-page="page" :total="total" :page-size="size" layout="prev,pager,next,total" @current-change="load" class="mt-4" style="justify-content:flex-end" />
      </el-tab-pane>
      <el-tab-pane label="文章分类" name="categories">
        <ArticleCategoryManager />
      </el-tab-pane>
      <el-tab-pane label="文章标签" name="tags">
        <TagManager />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/utils/api'
import { ElMessage } from 'element-plus'
import TagManager from '@/components/admin/TagManager.vue'
import ArticleCategoryManager from '@/components/admin/ArticleCategoryManager.vue'

const activeTab = ref('list')
const list = ref([]); const loading = ref(false); const total = ref(0)
const page = ref(1); const size = ref(15); const selectedIds = ref([])
const filters = ref({ keyword: '', category: '', status: null })
const allTags = ref([])

onMounted(async () => {
  try { const r = await api.get('/tags'); if (r.data?.code===200) allTags.value = r.data.data||[] } catch {}
  await load()
})

async function load() {
  loading.value = true
  try {
    const p = { current: page.value, size: size.value, category: filters.value.category||undefined, keyword: filters.value.keyword||undefined }
    const r = await api.get('/articles/admin/all', { params: p })
    if (r.data?.code===200) { list.value = r.data.data.records||[]; total.value = r.data.data.total||0; await loadArticleTags() }
  } catch { ElMessage.error('加载失败') }
  loading.value = false
}

async function loadArticleTags() {
  const ps = list.value.map(async a => {
    try { const r = await api.get(`/articles/${a.id}/tags`); a._tags = (r.data?.code===200&&r.data.data)?allTags.value.filter(t=>r.data.data.includes(t.id)):[] } catch { a._tags = [] }
  })
  await Promise.all(ps)
}

function onSelect(rows) { selectedIds.value = rows.map(r=>r.id) }

async function batchCategory(cat) {
  try {
    for (const id of selectedIds.value) {
      const a = list.value.find(x=>x.id===id)
      if (a) await api.put(`/articles/${id}`, { title:a.title, summary:a.summary, content:a.content, coverUrl:a.coverUrl, category:cat, status:a.status, tagIds:(a._tags||[]).map(t=>t.id) })
    }
    ElMessage.success('已更新分类'); selectedIds.value=[]; await load()
  } catch { ElMessage.error('失败') }
}

async function batchAddTag(tagId) {
  try {
    for (const id of selectedIds.value) {
      const a = list.value.find(x=>x.id===id)
      if (a) {
        const currentTags = (a._tags||[]).map(t=>t.id)
        if (!currentTags.includes(tagId)) currentTags.push(tagId)
        await api.put(`/articles/${id}`, { title:a.title, summary:a.summary, content:a.content, coverUrl:a.coverUrl, category:a.category, status:a.status, tagIds:currentTags })
      }
    }
    ElMessage.success('已添加标签'); selectedIds.value=[]; await load()
  } catch { ElMessage.error('失败') }
}

async function batchStatus(s) {
  try { await api.put('/articles/admin/batch/status',{ids:selectedIds.value,status:s}); ElMessage.success('已更新'); selectedIds.value=[]; await load() } catch { ElMessage.error('失败') }
}
async function batchDelete() {
  try { await api.delete('/articles/admin/batch',{data:{ids:selectedIds.value}}); ElMessage.success('已删除'); selectedIds.value=[]; await load() } catch { ElMessage.error('删除失败') }
}
async function del(id) { try { await api.delete(`/articles/${id}`); ElMessage.success('已删除'); await load() } catch { ElMessage.error('失败') } }
function catLabel(c){const m={BLOG:'博客',PROJECT:'项目',DOC:'文档'};return m[c]||c||'-'}
function tagStyle(t){if(t?.color)return{backgroundColor:t.color+'20',borderColor:t.color,color:t.color};return{}}
function fmt(d){if(!d)return'';return new Date(d).toLocaleDateString('zh-CN')}
</script>
