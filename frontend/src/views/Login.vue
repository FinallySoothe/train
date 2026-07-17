<template>
  <div class="login">
    <div class="logo">
      <van-icon name="friends-o" size="64" color="#07c160" />
      <div class="title">增肌打卡</div>
      <div class="sub">56kg → 65kg 增肌增重计划</div>
    </div>

    <van-cell-group inset class="form">
      <van-field v-model="username" label="用户名" placeholder="3~20位字母数字下划线"
        clearable :rules="[{ required: true }]" />
      <van-field v-model="password" :type="pwdVisible ? 'text' : 'password'" label="密码"
        placeholder="至少4位" clearable
        :right-icon="pwdVisible ? 'eye-o' : 'closed-eye'"
        @click-right-icon="pwdVisible = !pwdVisible" />
    </van-cell-group>

    <div class="btn-area">
      <van-button type="success" block round @click="onSubmit">{{ isLogin ? '登录' : '注册' }}</van-button>
    </div>

    <div class="switch" @click="isLogin = !isLogin">
      {{ isLogin ? '没有账号？去注册' : '已有账号？去登录' }}
    </div>

    <div class="tip" v-if="isLogin">
      默认账号：default / 123456
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showSuccessToast } from 'vant'
import { api, setToken } from '../api'

const router = useRouter()
const username = ref('')
const password = ref('')
const pwdVisible = ref(false)
const isLogin = ref(true)

async function onSubmit() {
  if (!username.value || username.value.length < 3) {
    showToast('用户名至少3位')
    return
  }
  if (!password.value || password.value.length < 4) {
    showToast('密码至少4位')
    return
  }
  try {
    if (isLogin.value) {
      const res = await api.login(username.value, password.value)
      setToken(res.token)
      showSuccessToast('登录成功')
      router.replace('/')
    } else {
      await api.register(username.value, password.value)
      showSuccessToast('注册成功，请登录')
      isLogin.value = true
    }
  } catch {
    // api.js 拦截器已弹出错误提示
  }
}
</script>

<style scoped>
.login { min-height: 100vh; background: #f7f8fa; padding-top: 60px; }
.logo { text-align: center; margin-bottom: 32px; }
.title { font-size: 22px; font-weight: 600; margin-top: 12px; }
.sub { font-size: 13px; color: #969799; margin-top: 4px; }
.form { margin-top: 24px; }
.btn-area { padding: 24px 16px 12px; }
.switch { text-align: center; color: #07c160; font-size: 14px; margin-top: 16px; }
.tip { text-align: center; color: #969799; font-size: 12px; margin-top: 24px; }
</style>
