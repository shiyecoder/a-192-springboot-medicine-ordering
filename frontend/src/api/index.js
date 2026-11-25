/**
 * API接口统一管理
 */
import request from '../utils/request'

/* ==================== 用户相关 ==================== */
export const userApi = {
  login: (data) => request.post('/api/user/login', data),
  register: (data) => request.post('/api/user/register', data),
  getUserInfo: () => request.get('/api/user/info'),
  getList: (params) => request.get('/api/user/list', { params }),
  update: (data) => request.put('/api/user/update', data),
  delete: (id) => request.delete(`/api/user/delete/${id}`),
  updatePassword: (data) => request.put('/api/user/password', data),
  updateAvatar: (data) => request.put('/api/user/avatar', data),
  countByRole: () => request.get('/api/user/countByRole'),
  countTotal: () => request.get('/api/user/countTotal')
}

/* ==================== 角色相关 ==================== */
export const roleApi = {
  getAll: () => request.get('/api/role/all'),
  getList: (params) => request.get('/api/role/list', { params }),
  getById: (id) => request.get(`/api/role/${id}`),
  save: (data) => request.post('/api/role/save', data),
  update: (data) => request.put('/api/role/update', data),
  delete: (id) => request.delete(`/api/role/delete/${id}`),
  assignMenus: (data) => request.post('/api/role/assignMenus', data),
  getMenuIds: (roleId) => request.get(`/api/role/menuIds/${roleId}`)
}

/* ==================== 菜单相关 ==================== */
export const menuApi = {
  getAll: () => request.get('/api/menu/all'),
  getList: (params) => request.get('/api/menu/list', { params }),
  getById: (id) => request.get(`/api/menu/${id}`),
  getTree: (roleId) => request.get(`/api/menu/tree/${roleId}`),
  save: (data) => request.post('/api/menu/save', data),
  update: (data) => request.put('/api/menu/update', data),
  delete: (id) => request.delete(`/api/menu/delete/${id}`)
}

/* ==================== 药品分类相关 ==================== */
export const categoryApi = {
  getAll: () => request.get('/api/category/all'),
  getList: (params) => request.get('/api/category/list', { params }),
  getTree: () => request.get('/api/category/tree'),
  getById: (id) => request.get(`/api/category/${id}`),
  save: (data) => request.post('/api/category/save', data),
  update: (data) => request.put('/api/category/update', data),
  delete: (id) => request.delete(`/api/category/delete/${id}`),
  countMedicine: () => request.get('/api/category/countMedicine')
}

/* ==================== 药品相关 ==================== */
export const medicineApi = {
  getList: (params) => request.get('/api/medicine/list', { params }),
  getById: (id) => request.get(`/api/medicine/${id}`),
  save: (data) => request.post('/api/medicine/save', data),
  update: (data) => request.put('/api/medicine/update', data),
  delete: (id) => request.delete(`/api/medicine/delete/${id}`),
  audit: (data) => request.put('/api/medicine/audit', data),
  getOnSale: (params) => request.get('/api/medicine/onSale', { params }),
  getTopSales: () => request.get('/api/medicine/topSales'),
  countTotal: () => request.get('/api/medicine/countTotal'),
  countByMerchant: () => request.get('/api/medicine/countByMerchant')
}

/* ==================== 商家相关 ==================== */
export const merchantApi = {
  getInfo: () => request.get('/api/merchant/info'),
  save: (data) => request.post('/api/merchant/save', data),
  getList: (params) => request.get('/api/merchant/list', { params }),
  audit: (data) => request.put('/api/merchant/audit', data)
}

/* ==================== 采购商相关 ==================== */
export const purchaserApi = {
  getInfo: () => request.get('/api/purchaser/info'),
  save: (data) => request.post('/api/purchaser/save', data),
  getList: (params) => request.get('/api/purchaser/list', { params }),
  audit: (data) => request.put('/api/purchaser/audit', data)
}

/* ==================== 收货地址相关 ==================== */
export const addressApi = {
  getList: () => request.get('/api/address/list'),
  save: (data) => request.post('/api/address/save', data),
  update: (data) => request.put('/api/address/update', data),
  delete: (id) => request.delete(`/api/address/delete/${id}`)
}

/* ==================== 购物车相关 ==================== */
export const cartApi = {
  getList: () => request.get('/api/cart/list'),
  add: (data) => request.post('/api/cart/add', data),
  update: (data) => request.put('/api/cart/update', data),
  delete: (id) => request.delete(`/api/cart/delete/${id}`),
  batchDelete: (ids) => request.delete('/api/cart/batch', { data: ids }),
  clear: () => request.delete('/api/cart/clear')
}

/* ==================== 订单相关 ==================== */
export const orderApi = {
  getList: (params) => request.get('/api/order/list', { params }),
  getById: (id) => request.get(`/api/order/${id}`),
  create: (data) => request.post('/api/order/create', data),
  pay: (data) => request.put('/api/order/pay', data),
  deliver: (id) => request.put(`/api/order/deliver/${id}`),
  finish: (id) => request.put(`/api/order/finish/${id}`),
  cancel: (id) => request.put(`/api/order/cancel/${id}`),
  countTotal: () => request.get('/api/order/countTotal'),
  countByStatus: () => request.get('/api/order/countByStatus'),
  monthlySales: () => request.get('/api/order/monthlySales'),
  merchantMonthlySales: () => request.get('/api/order/merchantMonthlySales'),
  sumTotal: () => request.get('/api/order/sumTotal'),
  merchantSumTotal: () => request.get('/api/order/merchantSumTotal')
}

/* ==================== 用药咨询相关 ==================== */
export const consultationApi = {
  getList: (params) => request.get('/api/consultation/list', { params }),
  getById: (id) => request.get(`/api/consultation/${id}`),
  save: (data) => request.post('/api/consultation/save', data),
  audit: (data) => request.put('/api/consultation/audit', data),
  reply: (data) => request.put('/api/consultation/reply', data),
  delete: (id) => request.delete(`/api/consultation/delete/${id}`)
}

/* ==================== 售后反馈相关 ==================== */
export const feedbackApi = {
  getList: (params) => request.get('/api/feedback/list', { params }),
  getById: (id) => request.get(`/api/feedback/${id}`),
  save: (data) => request.post('/api/feedback/save', data),
  audit: (data) => request.put('/api/feedback/audit', data),
  reply: (data) => request.put('/api/feedback/reply', data),
  delete: (id) => request.delete(`/api/feedback/delete/${id}`)
}

/* ==================== 库存预警相关 ==================== */
export const stockWarningApi = {
  getList: (params) => request.get('/api/stockWarning/list', { params }),
  getById: (id) => request.get(`/api/stockWarning/${id}`),
  save: (data) => request.post('/api/stockWarning/save', data),
  update: (data) => request.put('/api/stockWarning/update', data),
  delete: (id) => request.delete(`/api/stockWarning/delete/${id}`)
}

/* ==================== 优惠活动相关 ==================== */
export const promotionApi = {
  getList: (params) => request.get('/api/promotion/list', { params }),
  getById: (id) => request.get(`/api/promotion/${id}`),
  save: (data) => request.post('/api/promotion/save', data),
  update: (data) => request.put('/api/promotion/update', data),
  delete: (id) => request.delete(`/api/promotion/delete/${id}`),
  getActive: () => request.get('/api/promotion/active'),
  getActiveByMedicine: (medicineId) => request.get(`/api/promotion/activeByMedicine/${medicineId}`),
  getActiveByMedicines: (medicineIds) => request.post('/api/promotion/activeByMedicines', medicineIds)
}

/* ==================== 评价相关 ==================== */
export const reviewApi = {
  getList: (params) => request.get('/api/review/list', { params }),
  getById: (id) => request.get(`/api/review/${id}`),
  save: (data) => request.post('/api/review/save', data),
  audit: (data) => request.put('/api/review/audit', data),
  delete: (id) => request.delete(`/api/review/delete/${id}`)
}

/* ==================== 文件上传相关 ==================== */
export const fileApi = {
  upload: '/api/file/upload'
}

/* ==================== 仪表盘相关 ==================== */
export const dashboardApi = {
  getAdmin: () => request.get('/api/dashboard/admin'),
  getMerchant: () => request.get('/api/dashboard/merchant'),
  getPurchaser: () => request.get('/api/dashboard/purchaser'),
  getConsumer: () => request.get('/api/dashboard/consumer')
}
