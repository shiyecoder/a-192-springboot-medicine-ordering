/**
 * Vue Router路由配置
 * 通过 layout/wrapper.vue 根据角色自动切换布局：
 *   消费者 → 顶部导航布局
 *   其他角色 → 侧边栏管理后台布局
 */
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/login/register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('../views/layout/wrapper.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/dashboard/index.vue'), meta: { title: '首页' } },
      { path: 'user', name: 'UserManage', component: () => import('../views/user/index.vue'), meta: { title: '用户管理' } },
      { path: 'role', name: 'RoleManage', component: () => import('../views/role/index.vue'), meta: { title: '角色管理' } },
      { path: 'menu', name: 'MenuManage', component: () => import('../views/menu/index.vue'), meta: { title: '菜单管理' } },
      { path: 'category', name: 'CategoryManage', component: () => import('../views/category/index.vue'), meta: { title: '药品分类' } },
      { path: 'medicine', name: 'MedicineManage', component: () => import('../views/medicine/index.vue'), meta: { title: '商品管理' } },
      { path: 'medicine-audit', name: 'MedicineAudit', component: () => import('../views/medicine/audit.vue'), meta: { title: '药品审核' } },
      { path: 'merchant-info', name: 'MerchantInfo', component: () => import('../views/merchant/info.vue'), meta: { title: '商家资质' } },
      { path: 'purchaser-info', name: 'PurchaserInfo', component: () => import('../views/purchaser/info.vue'), meta: { title: '企业资质' } },
      { path: 'qualification', name: 'QualificationAudit', component: () => import('../views/merchant/audit.vue'), meta: { title: '资质审核' } },
      { path: 'order', name: 'OrderManage', component: () => import('../views/order/index.vue'), meta: { title: '订单管理' } },
      { path: 'order-monitor', name: 'OrderMonitor', component: () => import('../views/order/index.vue'), meta: { title: '订单监管' } },
      { path: 'cart', name: 'Cart', component: () => import('../views/cart/index.vue'), meta: { title: '购物车' } },
      { path: 'address', name: 'AddressManage', component: () => import('../views/address/index.vue'), meta: { title: '收货地址' } },
      { path: 'shop', name: 'MedicineShop', component: () => import('../views/shop/index.vue'), meta: { title: '药品购买' } },
      { path: 'purchase', name: 'PurchaseMedicine', component: () => import('../views/shop/index.vue'), meta: { title: '药品采购' } },
      { path: 'consultation', name: 'Consultation', component: () => import('../views/consultation/index.vue'), meta: { title: '用药咨询' } },
      { path: 'consultation-reply', name: 'ConsultationReply', component: () => import('../views/consultation/index.vue'), meta: { title: '咨询回复' } },
      { path: 'feedback', name: 'Feedback', component: () => import('../views/feedback/index.vue'), meta: { title: '售后反馈' } },
      { path: 'feedback-reply', name: 'FeedbackReply', component: () => import('../views/feedback/index.vue'), meta: { title: '售后处理' } },
      { path: 'stock', name: 'StockManage', component: () => import('../views/medicine/stock.vue'), meta: { title: '库存管理' } },
      { path: 'stock-warning', name: 'StockWarning', component: () => import('../views/stockWarning/index.vue'), meta: { title: '库存预警' } },
      { path: 'promotion', name: 'PromotionManage', component: () => import('../views/promotion/index.vue'), meta: { title: '优惠活动' } },
      { path: 'price-promotion', name: 'PricePromotion', component: () => import('../views/promotion/index.vue'), meta: { title: '价格优惠' } },
      { path: 'analysis', name: 'DataAnalysis', component: () => import('../views/dashboard/analysis.vue'), meta: { title: '经营分析' } },
      { path: 'audit-consultation', name: 'AuditConsultation', component: () => import('../views/audit/consultation.vue'), meta: { title: '用药咨询审核' } },
      { path: 'audit-feedback', name: 'AuditFeedback', component: () => import('../views/audit/feedback.vue'), meta: { title: '售后反馈审核' } },
      { path: 'review', name: 'Review', component: () => import('../views/review/index.vue'), meta: { title: '评价管理' } },
      { path: 'profile', name: 'Profile', component: () => import('../views/profile/index.vue'), meta: { title: '个人信息' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫 - 未登录跳转登录页
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login' || to.path === '/register') {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

export default router
