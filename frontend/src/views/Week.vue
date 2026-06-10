<template>
  <div class="week">
    <van-nav-bar title="本周安排" />

    <div class="week-nav">
      <van-button size="small" plain icon="arrow-left" @click="changeWeek(-1)" />
      <span class="week-label">{{ weekLabel }}</span>
      <van-button size="small" plain icon="arrow" :disabled="offset >= 0" @click="changeWeek(1)" />
    </div>

    <van-cell-group inset>
      <van-cell v-for="s in sessions" :key="s.id">
        <template #title>
          <div class="s-title">{{ s.dayTypeLabel }}</div>
          <div class="s-sub">{{ s.scheduledDate }}（{{ weekdayOf(s.scheduledDate) }}）
            <span v-if="s.completedAt">　完成于 {{ fmtTime(s.completedAt) }}</span>
          </div>
        </template>
        <template #value>
          <van-tag :type="tagType(s.status)" size="medium">{{ statusText(s.status) }}</van-tag>
        </template>
      </van-cell>
      <van-empty v-if="sessions.length === 0" description="这一周没有训练记录" />
    </van-cell-group>

    <div class="summary" v-if="sessions.length">
      已完成 {{ doneCount }} / {{ sessions.length }} 次<span v-if="missedCount">，错过 {{ missedCount }} 次</span>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { api, fmtDate } from '../api'

const offset = ref(0)
const sessions = ref([])

const WEEKDAYS = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']

function mondayOf(date) {
  const d = new Date(date)
  const day = d.getDay() === 0 ? 7 : d.getDay()
  d.setDate(d.getDate() - day + 1)
  return d
}

const weekStart = computed(() => {
  const m = mondayOf(new Date())
  m.setDate(m.getDate() + offset.value * 7)
  return m
})

const weekLabel = computed(() => {
  const start = weekStart.value
  const end = new Date(start)
  end.setDate(start.getDate() + 6)
  const name = offset.value === 0 ? '本周' : offset.value === -1 ? '上周' : `${Math.abs(offset.value)} 周前`
  return `${name}　${start.getMonth() + 1}/${start.getDate()} - ${end.getMonth() + 1}/${end.getDate()}`
})

const doneCount = computed(() => sessions.value.filter(s => s.status === 'DONE').length)
const missedCount = computed(() => sessions.value.filter(s => s.status === 'MISSED').length)

function fmtTime(iso) {
  return iso.replace('T', ' ').slice(0, 16)
}

function weekdayOf(dateStr) {
  return WEEKDAYS[new Date(dateStr).getDay()]
}

function tagType(status) {
  return status === 'DONE' ? 'success' : status === 'MISSED' ? 'danger' : 'primary'
}

function statusText(status) {
  return status === 'DONE' ? '已完成' : status === 'MISSED' ? '已错过' : '待完成'
}

async function load() {
  sessions.value = await api.week(fmtDate(weekStart.value))
}

function changeWeek(delta) {
  offset.value += delta
  load()
}

load()
</script>

<style scoped>
.week-nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 24px;
}
.week-label { font-size: 15px; font-weight: 600; }
.s-title { font-size: 14px; font-weight: 500; }
.s-sub { font-size: 12px; color: #969799; margin-top: 2px; }
.summary { text-align: center; color: #646566; font-size: 13px; margin-top: 14px; }
</style>
