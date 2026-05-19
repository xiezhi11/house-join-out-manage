<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title">物资档案管理</div>
      <el-button type="primary" @click="handleAdd">新增物资</el-button>
    </div>

    <div class="search-bar">
      <el-input v-model="keyword" placeholder="请输入物资编码或名称" clearable style="width: 300px" />
      <el-button type="primary" @click="loadList">查询</el-button>
    </div>

    <el-table :data="tableData" border stripe>
      <el-table-column prop="materialCode" label="物资编码" width="120" />
      <el-table-column prop="materialName" label="物资名称" width="150" />
      <el-table-column prop="spec" label="规格型号" width="200" />
      <el-table-column prop="unit" label="单位" width="80" />
      <el-table-column prop="stockQuantity" label="库存数量" width="100" />
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" ref="formRef" :rules="rules" label-width="100px">
        <el-form-item label="物资编码" prop="materialCode">
          <el-input v-model="form.materialCode" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="物资名称" prop="materialName">
          <el-input v-model="form.materialName" />
        </el-form-item>
        <el-form-item label="规格型号" prop="spec">
          <el-input v-model="form.spec" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="form.unit" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { materialApi } from '@/api'

const keyword = ref('')
const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref()

const form = reactive({
  id: null,
  materialCode: '',
  materialName: '',
  spec: '',
  unit: ''
})

const rules = {
  materialCode: [{ required: true, message: '请输入物资编码', trigger: 'blur' }],
  materialName: [{ required: true, message: '请输入物资名称', trigger: 'blur' }],
  unit: [{ required: true, message: '请输入单位', trigger: 'blur' }]
}

const loadList = async () => {
  tableData.value = await materialApi.list(keyword.value)
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增物资'
  Object.assign(form, { id: null, materialCode: '', materialName: '', spec: '', unit: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑物资'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该物资吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    await materialApi.delete(row.id)
    ElMessage.success('删除成功')
    loadList()
  }).catch(() => {})
}

const handleSubmit = async () => {
  await formRef.value.validate()
  if (isEdit.value) {
    await materialApi.update(form)
    ElMessage.success('修改成功')
  } else {
    await materialApi.create(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadList()
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

onMounted(() => {
  loadList()
})
</script>
