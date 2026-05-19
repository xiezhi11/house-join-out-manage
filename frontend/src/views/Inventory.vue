<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title">库存查询</div>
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
      <el-table-column prop="stockQuantity" label="当前库存数量" width="150">
        <template #default="{ row }">
          <span :style="{ color: row.stockQuantity < 10 ? 'red' : 'green' }">
            {{ row.stockQuantity }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { inventoryApi } from '@/api'

const keyword = ref('')
const tableData = ref([])

const loadList = async () => {
  tableData.value = await inventoryApi.list(keyword.value)
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

onMounted(() => {
  loadList()
})
</script>
