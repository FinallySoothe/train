import { createRouter, createWebHashHistory } from 'vue-router'
import Today from './views/Today.vue'
import Week from './views/Week.vue'
import Weight from './views/Weight.vue'

export default createRouter({
  history: createWebHashHistory(),
  routes: [
    { path: '/', component: Today },
    { path: '/week', component: Week },
    { path: '/weight', component: Weight }
  ]
})
