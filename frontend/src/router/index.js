import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/material' },
  { path: '/material', component: () => import('@/views/Material.vue') },
  { path: '/inbound', component: () => import('@/views/InboundOrder.vue') },
  { path: '/outbound', component: () => import('@/views/OutboundOrder.vue') },
  { path: '/inventory', component: () => import('@/views/Inventory.vue') },
  { path: '/flow', component: () => import('@/views/InventoryFlow.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
