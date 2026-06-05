<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <div>
        <h2 class="text-xl font-semibold">导航分类管理</h2>
        <p class="text-sm text-gray-500 mt-1">管理站点导航的分类，用于对导航进行分组</p>
      </div>
      <el-button type="primary" @click="showAddDialog = true">新建分类</el-button>
    </div>
    
    <el-table :data="categories" style="width: 100%">
      <el-table-column prop="name" label="分类名称" />
      <el-table-column prop="code" label="分类代码" />
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column label="状态" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 1" type="success">启用</el-tag>
          <el-tag v-else type="info">禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <el-button size="small" @click="editCategory(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteCategory(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showAddDialog" :title="categoryForm.id ? '编辑分类' : '新建分类'" width="600px">
      <el-form :model="categoryForm" label-width="100px">
        <el-form-item label="分类名称" required>
          <el-input v-model="categoryForm.name" placeholder="例如：开发工具" />
        </el-form-item>
        <el-form-item label="分类代码">
          <el-input v-model="categoryForm.code" placeholder="例如：dev-tools" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="categoryForm.description" type="textarea" :rows="2" placeholder="分类描述" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="categoryForm.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="categoryForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="saveCategory">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const categories = ref([])
const showAddDialog = ref(false)
const categoryForm = ref({
  name: '',
  code: '',
  description: '',
  sortOrder: 0,
  status: 1
})

onMounted(() => {
  loadCategories()
})

async function loadCategories() {
  try {
    const response = await api.get('/navigation-categories')
    if (response.data && response.data.code === 200) {
      categories.value = response.data.data || []
    }
  } catch (error) {
    console.error('加载分类失败:', error)
    ElMessage.error('加载分类失败')
  }
}

function editCategory(category) {
  categoryForm.value = { ...category }
  showAddDialog.value = true
}

async function saveCategory() {
  if (!categoryForm.value.name) {
    ElMessage.warning('请填写分类名称')
    return
  }
  
  try {
    if (categoryForm.value.id) {
      await api.put(`/navigation-categories/${categoryForm.value.id}`, categoryForm.value)
    } else {
      await api.post('/navigation-categories', categoryForm.value)
    }
    ElMessage.success('保存成功')
    showAddDialog.value = false
    categoryForm.value = {
      name: '',
      code: '',
      description: '',
      sortOrder: 0,
      status: 1
    }
    loadCategories()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败: ' + (error.response?.data?.message || error.message))
  }
}

async function deleteCategory(id) {
  try {
    await ElMessageBox.confirm('确定要删除这个分类吗？删除后，该分类下的导航将变为未分类。', '提示', {
      type: 'warning'
    })
    await api.delete(`/navigation-categories/${id}`)
    ElMessage.success('删除成功')
    loadCategories()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}
</script>

