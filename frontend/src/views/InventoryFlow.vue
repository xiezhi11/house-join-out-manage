<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title">库存流水</div>
    </div>

    <div class="search-bar">
      <el-input v-model="materialCode" placeholder="请输入物资编码" clearable style="width: 300px" />
      <el-button type="primary" @click="loadList">查询</el-button>
    </div>

    <el-table :data="tableData" border stripe>
      <el-table-column prop="flowNo" label="流水编号" width="200" />
      <el-table-column prop="materialCode" label="物资编码" width="120" />
      <el-table-column prop="materialName" label="物资名称" width="120" />
      <el-table-column prop="businessTypeDesc" label="业务类型" width="100">
        <template #default="{ row }">
          <el-tag :type="row.businessType === 1 ? 'success' : 'warning'">
            {{ row.businessTypeDesc }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="businessNo" label="业务单号" width="200" />
      <el-table-column prop="inboundQuantity" label="入库数量" width="100">
        <template #default="{ row }">
          <span v-if="row.inboundQuantity > 0" style="color: green">+{{ row.inboundQuantity }}</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="outboundQuantity" label="出库数量" width="100">
        <template #default="{ row }">
          <span v-if="row.outboundQuantity > 0" style="color: red">-{{ row.outboundQuantity }}</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="beforeStock" label="变动前库存" width="120" />
      <el-table-column prop="afterStock" label="变动后库存" width="120" />
      <el-table-column prop="operator" label="操作人" width="100" />
      <el-table-column prop="operateTime" label="操作时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.operateTime) }}
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { inventoryFlowApi } from '@/api'

const materialCode = ref('')
const tableData = ref([])

const loadList = async () => {
  tableData.value = await inventoryFlowApi.list(materialCode.value)
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

onMounted(() => {
  loadList()
})
</script>
