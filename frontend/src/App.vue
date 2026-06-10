<template>
  <div class="page-wrap">
    <router-view />
    <van-tabbar route fixed placeholder>
      <van-tabbar-item replace to="/" icon="todo-list-o">今日</van-tabbar-item>
      <van-tabbar-item replace to="/week" icon="calendar-o">本周</van-tabbar-item>
      <van-tabbar-item replace to="/weight" icon="chart-trending-o">体重</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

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
