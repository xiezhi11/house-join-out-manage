<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title">出库单管理</div>
      <el-button type="primary" @click="handleAdd">新增出库单</el-button>
    </div>

    <div class="search-bar">
      <el-input v-model="keyword" placeholder="请输入出库单号" clearable style="width: 300px" />
      <el-button type="primary" @click="loadList">查询</el-button>
    </div>

    <el-table :data="tableData" border stripe>
      <el-table-column prop="orderNo" label="出库单号" width="200" />
      <el-table-column prop="statusDesc" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'info' : 'success'">{{ row.statusDesc }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="operator" label="操作人" width="100" />
      <el-table-column prop="operateTime" label="操作时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.operateTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" />
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleView(row)">查看</el-button>
          <el-button size="small" @click="handleEdit(row)" :disabled="row.status !== 0">编辑</el-button>
          <el-button size="small" type="success" @click="handleConfirm(row)" :disabled="row.status !== 0">确认出库</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)" :disabled="row.status !== 0">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="900px" :close-on-click-modal="false">
      <el-form :model="form" ref="formRef" :rules="rules" label-width="100px">
        <el-form-item label="操作人" prop="operator">
          <el-input v-model="form.operator" :disabled="isView" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="2" :disabled="isView" />
        </el-form-item>
        <el-form-item label="出库明细">
          <div>
            <el-button size="small" type="primary" @click="addDetail" :disabled="isView">添加明细</el-button>
            <el-table :data="form.details" border size="small" class="detail-table">
              <el-table-column prop="materialCode" label="物资编码" width="120">
                <template #default="{ row, $index }">
                  <el-select v-model="row.materialCode" placeholder="选择物资" @change="onMaterialChange($index)" :disabled="isView">
                    <el-option v-for="m in materialList" :key="m.materialCode" :label="m.materialCode + ' - ' + m.materialName + ' (库存:' + m.stockQuantity + ')'" :value="m.materialCode" />
                  </el-select>
                </template>
              </el-table-column>
              <el-table-column prop="materialName" label="物资名称" width="120" />
              <el-table-column prop="spec" label="规格型号" width="150" />
              <el-table-column prop="unit" label="单位" width="80" />
              <el-table-column prop="quantity" label="出库数量" width="120">
                <template #default="{ row }">
                  <el-input-number v-model="row.quantity" :min="1" :disabled="isView" />
                </template>
              </el-table-column>
              <el-table-column label="操作" width="80" v-if="!isView">
                <template #default="{ $index }">
                  <el-button size="small" type="danger" @click="removeDetail($index)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleSubmit" v-if="!isView">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { outboundOrderApi, materialApi } from '@/api'

const keyword = ref('')
const tableData = ref([])
const materialList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const isView = ref(false)
const formRef = ref()

const form = reactive({
  id: null,
  orderNo: '',
  operator: '',
  remark: '',
  details: []
})

const rules = {
  operator: [{ required: true, message: '请输入操作人', trigger: 'blur' }]
}

const loadList = async () => {
  tableData.value = await outboundOrderApi.list(keyword.value)
}

const loadMaterials = async () => {
  materialList.value = await materialApi.list()
}

const handleAdd = () => {
  isEdit.value = false
  isView.value = false
  dialogTitle.value = '新增出库单'
  Object.assign(form, { id: null, orderNo: '', operator: '', remark: '', details: [] })
  form.details = []
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  isView.value = false
  dialogTitle.value = '编辑出库单'
  Object.assign(form, row)
  form.details = JSON.parse(JSON.stringify(row.details))
  dialogVisible.value = true
}

const handleView = (row) => {
  isEdit.value = false
  isView.value = true
  dialogTitle.value = '查看出库单'
  Object.assign(form, row)
  form.details = JSON.parse(JSON.stringify(row.details))
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该出库单吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    await outboundOrderApi.delete(row.id)
    ElMessage.success('删除成功')
    loadList()
  }).catch(() => {})
}

const handleConfirm = (row) => {
  ElMessageBox.confirm('确认出库后将扣减库存，确定要确认吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    await outboundOrderApi.confirm(row.id)
    ElMessage.success('出库成功')
    loadList()
  }).catch(() => {})
}

const addDetail = () => {
  form.details.push({
    id: null,
    materialCode: '',
    materialName: '',
    spec: '',
    unit: '',
    quantity: 1
  })
}

const removeDetail = (index) => {
  form.details.splice(index, 1)
}

const onMaterialChange = (index) => {
  const material = materialList.value.find(m => m.materialCode === form.details[index].materialCode)
  if (material) {
    form.details[index].materialName = material.materialName
    form.details[index].spec = material.spec
    form.details[index].unit = material.unit
  }
}

const handleSubmit = async () => {
  if (form.details.length === 0) {
    ElMessage.error('请添加出库明细')
    return
  }
  for (const d of form.details) {
    if (!d.materialCode || !d.quantity) {
      ElMessage.error('请完善明细信息')
      return
    }
  }
  await formRef.value.validate()
  if (isEdit.value) {
    await outboundOrderApi.update(form)
    ElMessage.success('修改成功')
  } else {
    await outboundOrderApi.create(form)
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
  loadMaterials()
})
</script>
