import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    } else {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  error => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export const materialApi = {
  list: (keyword) => request.get('/material/list', { params: { keyword } }),
  get: (id) => request.get(`/material/${id}`),
  getByCode: (code) => request.get(`/material/code/${code}`),
  create: (data) => request.post('/material', data),
  update: (data) => request.put('/material', data),
  delete: (id) => request.delete(`/material/${id}`)
}

export const inboundOrderApi = {
  list: (keyword) => request.get('/inbound-order/list', { params: { keyword } }),
  get: (id) => request.get(`/inbound-order/${id}`),
  create: (data) => request.post('/inbound-order', data),
  update: (data) => request.put('/inbound-order', data),
  delete: (id) => request.delete(`/inbound-order/${id}`),
  confirm: (id) => request.post(`/inbound-order/confirm/${id}`)
}

export const outboundOrderApi = {
  list: (keyword) => request.get('/outbound-order/list', { params: { keyword } }),
  get: (id) => request.get(`/outbound-order/${id}`),
  create: (data) => request.post('/outbound-order', data),
  update: (data) => request.put('/outbound-order', data),
  delete: (id) => request.delete(`/outbound-order/${id}`),
  confirm: (id) => request.post(`/outbound-order/confirm/${id}`)
}

export const inventoryApi = {
  list: (keyword) => request.get('/inventory/list', { params: { keyword } })
}

export const inventoryFlowApi = {
  list: (materialCode) => request.get('/inventory-flow/list', { params: { materialCode } })
}
