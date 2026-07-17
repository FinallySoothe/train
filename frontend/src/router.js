import { createRouter, createWebHashHistory } from 'vue-router'
import Today from './views/Today.vue'
import Week from './views/Week.vue'
import Weight from './views/Weight.vue'
import Login from './views/Login.vue'

const routes = [
  { path: '/', component: Today, meta: { requireAuth: true } },
  { path: '/week', component: Week, meta: { requireAuth: true } },
  { path: '/weight', component: Weight, meta: { requireAuth: true } },
  { path: '/login', component: Login }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  if (to.meta.requireAuth && !token) {
    return '/login'
  }
  if (to.path === '/login' && token) {
    return '/'
  }
})

export default router