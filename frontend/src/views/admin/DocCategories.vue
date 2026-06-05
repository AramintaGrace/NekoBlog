<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-xl font-semibold">文档分类管理</h2>
      <el-button type="primary" @click="showAddDialog">新增分类</el-button>
    </div>
    
    <el-table :data="categories" style="width: 100%" v-loading="loading">
      <el-table-column prop="code" label="分类代码" width="200" />
      <el-table-column prop="name" label="分类名称" width="200" />
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column prop="docCount" label="文档数量" width="100" align="center">
        <template #default="scope">
          <el-tag>{{ scope.row.docCount || 0 }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" width="100" align="center" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="editCategory(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteCategory(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="分类代码" required>
          <el-input v-model="form.code" placeholder="如：0x00_读论文" />
        </el-form-item>
        <el-form-item label="分类名称" required>
          <el-input v-model="form.name" placeholder="分类名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="分类描述" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="父分类">
          <el-select v-model="form.parentId" clearable placeholder="选择父分类（可选）">
            <el-option
              v-for="cat in categories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
              :disabled="cat.id === form.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCategory">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import api from '@/utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const categories = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = ref({
  id: null,
  code: '',
  name: '',
  description: '',
  sortOrder: 0,
  parentId: null
})

const dialogTitle = computed(() => {
  return form.value.id ? '编辑分类' : '新增分类'
})

onMounted(() => {
  loadCategories()
})

async function loadCategories() {
  loading.value = true
  try {
    const response = await api.get('/doc-categories')
    if (response.data && response.data.code === 200) {
      categories.value = response.data.data || []
    }
  } catch (error) {
    console.error('加载分类失败:', error)
    ElMessage.error('加载分类失败: ' + (error.response?.data?.message || error.message))
  } finally {
    loading.value = false
  }
}

function showAddDialog() {
  form.value = {
    id: null,
    code: '',
    name: '',
    description: '',
    sortOrder: 0,
    parentId: null
  }
  dialogVisible.value = true
}

function editCategory(category) {
  form.value = {
    id: category.id,
    code: category.code,
    name: category.name,
    description: category.description || '',
    sortOrder: category.sortOrder || 0,
    parentId: category.parentId || null
  }
  dialogVisible.value = true
}

async function saveCategory() {
  if (!form.value.code || !form.value.name) {
    ElMessage.warning('请填写分类代码和名称')
    return
  }

  try {
    if (form.value.id) {
      await api.put(`/doc-categories/${form.value.id}`, form.value)
      ElMessage.success('更新成功')
    } else {
      await api.post('/doc-categories', form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadCategories()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败: ' + (error.response?.data?.message || error.message))
  }
}

async function deleteCategory(id) {
  try {
    await ElMessageBox.confirm('确定要删除这个分类吗？如果分类下有文档，将无法删除。', '提示', {
      type: 'warning'
    })
    await api.delete(`/doc-categories/${id}`)
    ElMessage.success('删除成功')
    loadCategories()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败: ' + (error.response?.data?.message || error.message))
    }
  }
}
</script>

