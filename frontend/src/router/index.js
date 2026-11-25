/**
 * 路由配置
 */
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  { path: '/register', name: 'Register', component: () => import('../views/Register.vue') },
  { path: '/forgot-password', name: 'ForgotPassword', component: () => import('../views/ForgotPassword.vue') },
  {
    path: '/',
    component: () => import('../layouts/FrontLayout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('../views/Home.vue') },
      { path: 'products', name: 'Products', component: () => import('../views/ProductList.vue') },
      { path: 'product/:id', name: 'ProductDetail', component: () => import('../views/ProductDetail.vue') },
      { path: 'cart', name: 'Cart', component: () => import('../views/Cart.vue') },
      { path: 'order/confirm', name: 'OrderConfirm', component: () => import('../views/OrderConfirm.vue') },
      { path: 'orders', name: 'Orders', component: () => import('../views/OrderList.vue') },
      { path: 'order/:id', name: 'OrderDetail', component: () => import('../views/OrderDetail.vue') },
      { path: 'user', name: 'UserCenter', component: () => import('../views/UserCenter.vue') },
      { path: 'culture', name: 'Culture', component: () => import('../views/Culture.vue') },
      { path: 'culture/:id', name: 'CultureDetail', component: () => import('../views/CultureDetail.vue') },
      { path: 'announcements', name: 'AnnouncementList', component: () => import('../views/AnnouncementList.vue') },
      { path: 'messages', name: 'Messages', component: () => import('../views/Messages.vue') },
    ]
  },
  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    children: [
      { path: '', name: 'Dashboard', component: () => import('../views/admin/Dashboard.vue') },
      { path: 'users', name: 'UserManage', component: () => import('../views/admin/UserManage.vue') },
      { path: 'products', name: 'ProductManage', component: () => import('../views/admin/ProductManage.vue') },
      { path: 'categories', name: 'CategoryManage', component: () => import('../views/admin/CategoryManage.vue') },
      { path: 'orders', name: 'OrderManage', component: () => import('../views/admin/OrderManage.vue') },
      { path: 'reviews', name: 'ReviewManage', component: () => import('../views/admin/ReviewManage.vue') },
      { path: 'cultures', name: 'CultureManage', component: () => import('../views/admin/CultureManage.vue') },
      { path: 'announcements', name: 'AnnouncementManage', component: () => import('../views/admin/AnnouncementManage.vue') },
      { path: 'profile', name: 'AdminProfile', component: () => import('../views/admin/AdminProfile.vue') },
      { path: 'messages', name: 'AdminMessages', component: () => import('../views/Messages.vue') },
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫 - 需要登录的页面检查
router.beforeEach((to, from, next) => {
  // 用户信息存储在 sessionStorage（关闭浏览器即失效）
  const user = JSON.parse(sessionStorage.getItem('user') || 'null')
  const needAuth = ['/cart', '/orders', '/user', '/admin', '/messages']
  const isProtected = needAuth.some(p => to.path.startsWith(p))

  if (isProtected && !user) {
    next('/login')
  } else if (to.path.startsWith('/admin') && user && user.role === 2) {
    // 消费者不能访问管理后台
    next('/')
  } else if ((to.path.startsWith('/cart') || to.path.startsWith('/orders') || to.path.startsWith('/order/')) && user && user.role === 1) {
    // 商家不能访问购物车与订单（商家不下单）
    next('/admin')
  } else {
    next()
  }
})

export default router
