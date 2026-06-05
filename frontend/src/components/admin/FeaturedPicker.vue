<template>
  <div>
    <div class="flex items-center gap-2 mb-3">
      <span class="text-sm text-gray-500">已选 {{ selected.length }} 项（最多6项）</span>
      <el-button size="small" type="primary" @click="save" :loading="saving">保存推荐</el-button>
    </div>
    <el-table :data="filteredList" @selection-change="onSelect" stripe size="small" max-height="400" ref="tableRef">
      <el-table-column type="selection" width="40" :selectable="()=>selected.length<6" />
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="标题" min-width="200">
        <template #default="{row}">{{ row.title || row.name }}</template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="{row}">
          <el-tag :type="(row.status===1)?'success':'info'" size="small">{{ (row.status===1)?'已发布':'草稿' }}</el-tag>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import api from '@/utils/api'
import { ElMessage } from 'element-plus'

const props = defineProps({ type:{type:String,required:true}, apiUrl:{type:String,required:true}, params:{type:Object,default:()=>({})} })

const allList = ref([])
const selected = ref([])
const saving = ref(false)
const tableRef = ref(null)

const filteredList = computed(() => {
  return allList.value.filter(item => (item.status === 1))
})

onMounted(async () => {
  // Load all items
  try {
    const r = await api.get(props.apiUrl, { params: { current:1, size:200, ...props.params } })
    if (r.data?.code===200) {
      const data = r.data.data
      allList.value = data.records || data || []
    }
  } catch {}

  // Load already featured IDs
  try {
    const r = await api.get(`/featured/ids/${props.type}`)
    if (r.data?.code===200) {
      const ids = r.data.data || []
      selected.value = ids.map(String)
      await nextTick()
      // Select rows in table
      if (tableRef.value) {
        allList.value.forEach(row => {
          if (ids.includes(row.id)) tableRef.value.toggleRowSelection(row, true)
        })
      }
    }
  } catch {}
})

function onSelect(rows) { selected.value = rows.map(r => r.id) }

async function save() {
  saving.value = true
  try {
    await api.post('/featured', { type: props.type, ids: selected.value })
    ElMessage.success('推荐已保存')
  } catch { ElMessage.error('保存失败') }
  finally { saving.value = false }
}
</script>
