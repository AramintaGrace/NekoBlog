<template>
  <div>
    <h2 class="text-xl font-semibold mb-4">{{ projectId ? '编辑项目' : '新建项目' }}</h2>

    <el-form :model="form" label-width="100px">
      <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
      <el-form-item label="分类">
        <el-select v-model="form.category" clearable placeholder="可不选">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.code" />
        </el-select>
        <div class="text-xs text-gray-400 mt-1">可选，不选则无分类</div>
      </el-form-item>
      <el-form-item label="标签">
        <el-select v-model="form.tagIds" multiple filterable clearable placeholder="可不选" style="width:100%">
          <el-option v-for="tag in allTags" :key="tag.id" :label="tag.name" :value="tag.id">
            <span style="float:left">{{ tag.name }}</span>
            <span v-if="tag.color" style="float:right;color:#8492a6;font-size:13px"><span :style="{color:tag.color}">●</span></span>
          </el-option>
        </el-select>
        <div class="text-xs text-gray-400 mt-1">可选，不选则无标签</div>
      </el-form-item>
      <el-form-item label="置顶">
        <el-switch v-model="form.isTop" active-text="置顶" />
      </el-form-item>
      <el-form-item label="封面">
        <div class="flex flex-col sm:flex-row items-start sm:items-center gap-3">
          <div class="flex-1 w-full sm:w-auto">
            <FileUploader
              folder="covers"
              accept="image/*"
              :max-size="5 * 1024 * 1024"
              :multiple="false"
              :show-upload-button="true"
              :hide-preview="true"
              :removable="false"
              @uploaded="handleCoverUploaded"
            />
          </div>
          <div v-if="form.coverUrl" class="flex items-center gap-3">
            <img :src="form.coverUrl" alt="封面" class="max-w-[150px] sm:max-w-[200px] max-h-[100px] sm:max-h-[120px] rounded-lg object-cover border border-gray-200 dark:border-gray-600" />
            <el-button type="danger" size="small" @click="removeCover">删除封面</el-button>
          </div>
        </div>
      </el-form-item>
      <el-form-item label="上传Markdown">
        <div style="display:flex;align-items:center;gap:10px;">
          <el-upload :auto-upload="false" :show-file-list="false" :on-change="handleMdFile" accept=".md,.markdown">
            <el-button>选择Markdown文件</el-button>
          </el-upload>
          <span v-if="mdFileName" class="text-sm text-gray-500">{{ mdFileName }}</span>
        </div>
        <div class="text-xs text-gray-400 mt-1">支持 .md 和 .markdown 文件</div>
      </el-form-item>
      <el-form-item label="内容"><div id="vditor" style="height:500px;"></div></el-form-item>
      <el-form-item>
        <el-button type="primary" @click="saveDraft">保存草稿</el-button>
        <el-button type="success" @click="publish">发布</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '@/utils/api'
import { ElMessage } from 'element-plus'
import Vditor from 'vditor'
import 'vditor/dist/index.css'
import { useUserStore } from '@/stores/user'
import FileUploader from '@/components/FileUploader.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const projectId = ref(route.params.id ? parseInt(route.params.id) : null)
const vditor = ref(null)
const form = ref({ title:'', summary:'', content:'', coverUrl:'', category:'', isTop:false, tagIds:[] })
const allTags = ref([])
const categories = ref([])
const mdFileName = ref('')

const uploadHeaders = { Authorization: `Bearer ${userStore.token}` }

onMounted(async () => {
  await loadTags()
  vditor.value = new Vditor('vditor', {
    height:500, toolbarConfig:{pin:true}, cache:{enable:false},
    upload:{ url:`${api.defaults.baseURL}/files/upload`, headers: uploadHeaders, fieldName:'file', max:10*1024*1024, linkToImgUrl:`${api.defaults.baseURL}/files/upload`, linkToImgHeaders:uploadHeaders,
      format:(files,responseText)=>{
        const response = JSON.parse(responseText)
        if(response.code===200&&response.data&&response.data.url){
          const fileName = files[0]?.name||'image'
          return JSON.stringify({msg:'',code:0,data:{errFiles:[],succMap:{[fileName]:response.data.url}}})
        }
        return JSON.stringify({msg:response.message||'上传失败',code:1,data:{errFiles:files.map(f=>f.name),succMap:{}}})
      }
    }
  })
  if (projectId.value) await loadProject()
})

onBeforeUnmount(() => { if(vditor.value) vditor.value.destroy() })

async function loadTags() {
  try {
    const [tagRes, catRes] = await Promise.all([api.get('/project-tags'), api.get('/project-categories')])
    if (tagRes.data?.code===200) allTags.value = tagRes.data.data||[]
    if (catRes.data?.code===200) categories.value = catRes.data.data||[]
  } catch(e){console.error(e)}
}

async function loadProject() {
  try {
    const response = await api.get(`/projects/${projectId.value}`)
    if (response.data?.code===200&&response.data.data) {
      const project = response.data.data
      form.value = { title:project.title||'', summary:project.summary||'', content:project.content||'', coverUrl:project.coverUrl||'', category:project.category||'', isTop:project.isTop===1, tagIds:[] }
      if (vditor.value) vditor.value.setValue(form.value.content)
      try {
        const tagRes = await api.get(`/project-tags/project/${projectId.value}`)
        if (tagRes.data?.code===200) form.value.tagIds = tagRes.data.data||[]
      } catch(e){console.error(e)}
    }
  } catch(e){ console.error(e); ElMessage.error('加载失败') }
}

function handleMdFile(file) {
  const f = file.raw; if(!f) return
  if(!f.name.endsWith('.md')&&!f.name.endsWith('.markdown')){ElMessage.error('请选择.md文件');return}
  mdFileName.value = f.name
  const reader = new FileReader()
  reader.onload = e => { if(!form.value.title) form.value.title = f.name.replace(/\.(md|markdown)$/i,''); if(vditor.value) vditor.value.setValue(e.target.result); else form.value.content = e.target.result; ElMessage.success('文件读取成功') }
  reader.onerror = () => ElMessage.error('文件读取失败')
  reader.readAsText(f, 'UTF-8')
}

function handleCoverUploaded(fileObj) {
  if (fileObj?.url) { form.value.coverUrl = fileObj.url; ElMessage.success('封面上传成功') }
}
function removeCover(){ form.value.coverUrl=''; ElMessage.success('封面已删除') }

async function saveDraft(){ await save(0) }
async function publish(){ await save(1) }

async function save(status){
  if(!form.value.title?.trim()){ElMessage.warning('请输入标题');return}
  try {
    const content = vditor.value.getValue()
    const articleData = {
      title:form.value.title.trim(), summary:form.value.summary?.trim()||'', category:form.value.category||'',
      content:content, coverUrl:form.value.coverUrl||'', isTop:form.value.isTop?1:0,
      status:status
      // Note: tagIds removed — project tags are saved separately via project_tag_link
    }
    let response, projectId2
    if(projectId.value) { response = await api.put(`/projects/${projectId.value}`, articleData); projectId2 = projectId.value }
    else { response = await api.post('/projects', articleData); projectId2 = response.data?.data?.id }
    // Save project tag links separately
    if (projectId2) {
      await saveProjectTags(projectId2, form.value.tagIds || [])
    }
    ElMessage.success(status===1?'发布成功':'草稿保存成功')
    setTimeout(()=>router.push('/admin/projects'),500)
  } catch(e){ console.error(e); ElMessage.error('保存失败') }
}

async function saveProjectTags(articleId, tagIds) {
  // Clear existing links then insert new ones
  // Use individual project-tag API calls
  try {
    // Fetch current tags and delete extras, add new ones
    const currentRes = await api.get(`/project-tags/project/${articleId}`)
    const currentIds = (currentRes.data?.code === 200 ? currentRes.data.data : []) || []
    // Delete removed tags: We don't have a per-link delete API, so just skip for now — backend needs a batch link API
    // For now: just insert new tags that aren't already linked
    for (const tagId of tagIds) {
      if (!currentIds.includes(tagId)) {
        // We need a POST endpoint for project-tag links
        await api.post('/project-tags/link', { articleId, tagId })
      }
    }
    // Remove links that were deselected
    for (const oldId of currentIds) {
      if (!tagIds.includes(oldId)) {
        await api.delete(`/project-tags/link/${articleId}/${oldId}`)
      }
    }
  } catch (e) { console.error('Failed to save project tags:', e) }
}
</script>
