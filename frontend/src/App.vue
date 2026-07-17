<template>
  <div class="page-wrap">
    <router-view />
    <van-tabbar v-if="isLoggedIn" route fixed placeholder>
      <van-tabbar-item replace to="/" icon="todo-list-o">今日</van-tabbar-item>
      <van-tabbar-item replace to="/week" icon="calendar-o">本周</van-tabbar-item>
      <van-tabbar-item replace to="/weight" icon="chart-trending-o">体重</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const isLoggedIn = computed(() => {
  // 登录页不显示 tabbar，其他页面如果 token 存在则显示
  if (route.path === '/login') return false
  return !!localStorage.getItem('token')
})
</script>

<style>
body {
  margin: 0;
  background: #f7f8fa;
  font-family: -apple-system, "PingFang SC", "Microsoft YaHei", sans-serif;
}
.page-wrap {
  max-width: 540px;
  margin: 0 auto;
  min-height: 100vh;
}
</style>
