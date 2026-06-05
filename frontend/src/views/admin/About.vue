<template>
  <div class="max-w-4xl">
    <h2 class="text-xl font-bold mb-4">关于我</h2>
    <p class="text-sm text-gray-500 mb-4">编辑"关于我"页面的 Markdown 内容，支持 Markdown 语法</p>
    <div id="vditor" style="height:500px;"></div>
    <div class="mt-4">
      <el-button type="primary" @click="save" :loading="saving">保存</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import Vditor from 'vditor'
import 'vditor/dist/index.css'
import api from '@/utils/api'
import { ElMessage } from 'element-plus'

const vditor = ref(null)
const saving = ref(false)

onMounted(async () => {
  vditor.value = new Vditor('vditor', { height:500, toolbarConfig:{pin:true}, cache:{enable:false} })
  try {
    const r = await api.get('/profile/about')
    if (r.data?.code === 200 && vditor.value) vditor.value.setValue(r.data.data || '')
  } catch {}
})

onBeforeUnmount(() => { if(vditor.value) vditor.value.destroy() })

async function save() {
  saving.value = true
  try {
    const content = vditor.value?.getValue() || ''
    await api.put('/profile/about', { content })
    ElMessage.success('保存成功')
  } catch { ElMessage.error('保存失败') }
  finally { saving.value = false }
}
</script>
