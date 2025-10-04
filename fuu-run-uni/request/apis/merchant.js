import { request } from '@/request/request.js'
import { toRaw } from 'vue'

// 商家入驻与资料
export const applyMerchant = (data) =>
  request({ url: '/merchant/api/apply', method: 'post', data })

export const getOwnStoreInfo = () =>
  request({ url: '/merchant/api/store-info', method: 'get' })

export const updateStoreInfo = (data) =>
  request({ url: '/merchant/api/store-info', method: 'put', data })

// 分类管理
export const listMerchantCategories = () =>
  request({ url: '/merchant/api/product/category/list', method: 'get' })

export const createCategory = (data) =>
  request({ url: '/merchant/api/product/category', method: 'post', data })

export const updateCategory = (categoryId, data) =>
  request({ url: `/merchant/api/product/category/${categoryId}`, method: 'put', data })

export const deleteCategory = (categoryId) =>
  request({ url: `/merchant/api/product/category/${categoryId}`, method: 'delete' })

// 商品管理
export const listProducts = (categoryId) => {
  const config = { url: '/merchant/api/product/list', method: 'get' }
  if (categoryId) config.params = { categoryId }
  return request(config)
}

export const createProduct = (data) =>
  request({ url: '/merchant/api/product', method: 'post', data })

export const updateProduct = (productId, data) =>
  request({ url: `/merchant/api/product/${productId}`, method: 'put', data })

export const deleteProduct = (productId) =>
  request({ url: `/merchant/api/product/${productId}`, method: 'delete' })

// 商家订单
export const listMerchantOrders = (params) =>
  request({ url: '/merchant/api/order/list', method: 'get', params: toRaw(params) })

export const merchantAcceptOrder = (orderId) =>
  request({ url: `/merchant/api/order/${orderId}/accept`, method: 'post' })

export const merchantPreparedOrder = (orderId) =>
  request({ url: `/merchant/api/order/${orderId}/prepared`, method: 'post' })

// 面向消费者
export const listPublicMerchants = (params) =>
  request({ url: '/merchant/api/list', method: 'get', params: toRaw(params) })

export const getMerchantDetail = (merchantId, params) =>
  request({ url: `/merchant/api/detail/${merchantId}`, method: 'get', params: toRaw(params) })

export const submitMerchantOrder = (data) =>
  request({ url: '/merchant/api/order/create', method: 'post', data })

// 管理端（如需在小程序里做审核入口时使用）
export const listPendingMerchants = (params) =>
  request({ url: '/merchant/admin/list/pending', method: 'get', params: toRaw(params) })

export const approveMerchant = (merchantId) =>
  request({ url: `/merchant/admin/approve/${merchantId}`, method: 'post' })

export const rejectMerchant = (merchantId) =>
  request({ url: `/merchant/admin/reject/${merchantId}`, method: 'post' })
