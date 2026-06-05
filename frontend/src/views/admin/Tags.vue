<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-xl font-semibold">标签管理</h2>
      <el-button type="primary" @click="showAddDialog = true">新建标签</el-button>
    </div>
    
    <el-table :data="tags" style="width: 100%">
      <el-table-column prop="name" label="标签名" />
      <el-table-column prop="color" label="颜色" />
      <el-table-column prop="articleCount" label="文章数" />
      <el-table-column label="操作">
        <template #default="scope">
          <el-button size="small" @click="editTag(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteTag(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showAddDialog" title="新建标签">
      <el-form :model="tagForm" label-width="100px">
        <el-form-item label="标签名">
          <el-input v-model="tagForm.name" />
        </el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="tagForm.color" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="saveTag">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const tags = ref([])
const showAddDialog = ref(false)
const tagForm = ref({
  name: '',
  color: '#409EFF'
})

onMounted(() => {
  loadTags()
})

async function loadTags() {
  try {
    const response = await api.get('/tags')
    tags.value = response.data.data
  } catch (error) {
    console.error('加载标签失败:', error)
  }
}

function editTag(tag) {
  tagForm.value = { ...tag }
  showAddDialog.value = true
}

async function saveTag() {
  try {
    if (tagForm.value.id) {
      await api.put(`/tags/${tagForm.value.id}`, tagForm.value)
    } else {
      await api.post('/tags', tagForm.value)
    }
    ElMessage.success('保存成功')
    showAddDialog.value = false
    loadTags()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

async function deleteTag(id) {
  try {
    await ElMessageBox.confirm('确定要删除这个标签吗？', '提示', {
      type: 'warning'
    })
    await api.delete(`/tags/${id}`)
    ElMessage.success('删除成功')
    loadTags()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}
</script>

