<template>
  <el-container class="layout-container">
    <el-header class="header">
      <div class="title">仓库入库出库管理系统</div>
    </el-header>
    <el-container>
      <el-aside width="200px" class="aside">
        <el-menu
          :default-active="activeMenu"
          router
          background-color="#545c64"
          text-color="#fff"
          active-text-color="#ffd04b">
          <el-menu-item index="/material">
            <el-icon><Box /></el-icon>
            <span>物资档案</span>
          </el-menu-item>
          <el-menu-item index="/inbound">
            <el-icon><Download /></el-icon>
            <span>入库单管理</span>
          </el-menu-item>
          <el-menu-item index="/outbound">
            <el-icon><Upload /></el-icon>
            <span>出库单管理</span>
          </el-menu-item>
          <el-menu-item index="/inventory">
            <el-icon><DataLine /></el-icon>
            <span>库存查询</span>
          </el-menu-item>
          <el-menu-item index="/flow">
            <el-icon><List /></el-icon>
            <span>库存流水</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style scoped>
.layout-container {
  height: 100vh;
}
.header {
  background-color: #409eff;
  color: white;
  display: flex;
  align-items: center;
  padding: 0 20px;
}
.title {
  font-size: 20px;
  font-weight: bold;
}
.aside {
  background-color: #545c64;
}
.main {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>
