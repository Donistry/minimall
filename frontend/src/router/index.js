import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/',          name: 'Home',     component: () => import('@/views/HomeView.vue') },
  { path: '/product/:id', name: 'Detail', component: () => import('@/views/ProductDetail.vue') },
  { path: '/cart',      name: 'Cart',     component: () => import('@/views/CartView.vue'),     meta: { auth: true } },
  { path: '/orders',    name: 'Orders',   component: () => import('@/views/OrderView.vue'),    meta: { auth: true } },
  { path: '/login',     name: 'Login',    component: () => import('@/views/LoginView.vue') },
  { path: '/register',  name: 'Register', component: () => import('@/views/RegisterView.vue') },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.auth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
