<template>
  <div class="today">
    <van-nav-bar title="今日打卡" />

    <template v-if="dash">
      <!-- 提醒横幅 -->
      <div class="alert" :class="alertClass">{{ dash.alert.message }}</div>

      <!-- 本周进度 -->
      <van-cell-group inset class="block">
        <van-cell>
          <template #title>
            <span class="block-title">本周训练进度</span>
          </template>
          <template #value>
            <span class="progress-text">{{ dash.weekDone }} / {{ dash.weekTotal }}</span>
          </template>
        </van-cell>
        <div class="progress-bar">
          <van-progress :percentage="(dash.weekDone / dash.weekTotal) * 100" stroke-width="8"
            :show-pivot="false" color="#07c160" />
        </div>
      </van-cell-group>

      <!-- 今日训练 -->
      <van-cell-group inset class="block" v-if="dash.todaySession">
        <van-cell>
          <template #title>
            <span class="block-title">{{ dash.todaySession.dayTypeLabel }}</span>
            <van-tag class="status-tag" :type="dash.todaySession.status === 'DONE' ? 'success' : 'primary'">
              {{ dash.todaySession.status === 'DONE' ? '已完成' : '待完成' }}
            </van-tag>
          </template>
          <template #value>
            <van-button v-if="dash.todaySession.status === 'PENDING'" size="small" plain type="warning"
              @click="showPostpone = true">推迟</van-button>
          </template>
        </van-cell>

        <van-collapse v-model="openedExercises">
          <van-collapse-item v-for="ex in dash.todaySession.exercises" :key="ex.id" :name="ex.id">
            <template #title>
              <div class="ex-title">{{ ex.name }}</div>
              <div class="ex-sub">{{ ex.targetSets }} 组 × {{ ex.repRange }}<span v-if="lastSummary(ex)">　上次: {{ lastSummary(ex) }}</span></div>
            </template>
            <div v-for="(row, i) in logsForm[ex.id]" :key="i" class="set-row">
              <span class="set-no">第 {{ i + 1 }} 组</span>
              <van-field v-model="row.weightKg" type="number" placeholder="重量" class="set-input">
                <template #right-icon><span class="unit">kg</span></template>
              </van-field>
              <van-field v-model="row.reps" type="digit" placeholder="次数" class="set-input">
                <template #right-icon><span class="unit">次</span></template>
              </van-field>
            </div>
          </van-collapse-item>
        </van-collapse>

        <div class="btn-area" v-if="dash.todaySession.status === 'PENDING'">
          <van-button type="success" block round @click="onComplete">完成训练</van-button>
        </div>
      </van-cell-group>

      <!-- 休息日 -->
      <van-cell-group inset class="block" v-else>
        <van-cell title="今天没有安排训练" :label="nextLabel" icon="smile-o">
          <template #right-icon>
            <van-button v-if="dash.advanceCandidates?.length > 0" size="small" plain type="primary"
              @click="showAdvance = true">提前锻炼</van-button>
          </template>
        </van-cell>
      </van-cell-group>

      <!-- 六餐打卡 -->
      <van-cell-group inset class="block">
        <van-cell>
          <template #title><span class="block-title">六餐打卡</span></template>
          <template #value>
            <span class="progress-text">{{ checkedKcal }} / 3100 千卡</span>
          </template>
        </van-cell>
        <van-cell v-for="m in dash.meals" :key="m.mealType" clickable @click="toggleMeal(m)">
          <template #title>
            <div :class="{ 'meal-done': m.checked }">{{ m.time }} {{ m.name }} <span class="kcal">{{ m.calories }}千卡</span></div>
            <div class="ex-sub">{{ m.content }}</div>
          </template>
          <template #right-icon>
            <van-checkbox :model-value="m.checked" shape="square" @click.stop="toggleMeal(m)" />
          </template>
        </van-cell>
      </van-cell-group>

      <div class="footer-tip" v-if="dash.latestWeight">最近体重：{{ dash.latestWeight }} kg　目标 65 kg</div>
    </template>

    <!-- 推迟日期选择 -->
    <van-action-sheet v-model:show="showPostpone" title="推迟到哪天？（周日为硬截止）">
      <div class="postpone-list">
        <van-cell v-for="d in postponeOptions" :key="d.date" :title="d.label" clickable is-link
          @click="onPostpone(d.date)" />
        <van-empty v-if="postponeOptions.length === 0" description="本周已没有可推迟的日期" />
      </div>
    </van-action-sheet>

    <!-- 提前锻炼选择 -->
    <van-action-sheet v-model:show="showAdvance" title="今天要提前练哪个？">
      <div class="postpone-list">
        <van-cell v-for="s in dash.advanceCandidates" :key="s.id" :title="s.dayTypeLabel"
          :label="`原安排：${s.scheduledDate}`" clickable is-link @click="onAdvance(s.id)" />
        <van-empty v-if="!dash.advanceCandidates?.length" description="本周没有可提前的训练" />
      </div>
    </van-action-sheet>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { showConfirmDialog, showSuccessToast } from 'vant'
import { api } from '../api'

const dash = ref(null)
const openedExercises = ref([])
const logsForm = reactive({})
const showPostpone = ref(false)
const showAdvance = ref(false)

const WEEKDAYS = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']

async function load() {
  dash.value = await api.dashboard()
  if (dash.value.todaySession) {
    for (const ex of dash.value.todaySession.exercises) {
      logsForm[ex.id] = Array.from({ length: ex.targetSets }, (_, i) => {
        const done = ex.logs[i]
        const last = ex.lastLogs[i]
        return {
          weightKg: done ? String(done.weightKg) : last ? String(last.weightKg) : '',
          reps: done ? String(done.reps) : ''
        }
      })
    }
  }
}
load()

const alertClass = computed(() => {
  const level = dash.value?.alert?.level
  if (level === 'LAST_CHANCE' || level === 'IMPOSSIBLE') return 'alert-danger'
  if (level === 'INFO') return 'alert-info'
  if (level === 'ALL_DONE') return 'alert-success'
  return 'alert-rest'
})

const nextLabel = computed(() => {
  if (!dash.value?.nextTrainDate) return '本周训练已全部安排完'
  const d = new Date(dash.value.nextTrainDate)
  return `下次训练：${dash.value.nextTrainDate}（${WEEKDAYS[d.getDay()]}）${dash.value.nextTrainLabel}`
})

const checkedKcal = computed(() =>
  (dash.value?.meals || []).filter(m => m.checked).reduce((s, m) => s + m.calories, 0))

function lastSummary(ex) {
  return ex.lastLogs.map(l => `${Number(l.weightKg)}kg×${l.reps}`).join(' ')
}

const postponeOptions = computed(() => {
  if (!dash.value?.todaySession) return []
  const today = new Date(dash.value.date)
  const weekStart = new Date(dash.value.weekStart)
  const sunday = new Date(weekStart)
  sunday.setDate(weekStart.getDate() + 6)
  const options = []
  const d = new Date(today)
  d.setDate(d.getDate() + 1)
  for (; d <= sunday; d.setDate(d.getDate() + 1)) {
    const y = d.getFullYear()
    const m = String(d.getMonth() + 1).padStart(2, '0')
    const day = String(d.getDate()).padStart(2, '0')
    options.push({ date: `${y}-${m}-${day}`, label: `${m}-${day}（${WEEKDAYS[d.getDay()]}）` })
  }
  return options
})

async function onPostpone(date) {
  await api.postpone(dash.value.todaySession.id, date)
  showPostpone.value = false
  showSuccessToast('已推迟')
  await load()
}

async function onAdvance(sessionId) {
  await api.advance(sessionId, dash.value.date)
  showAdvance.value = false
  showSuccessToast('已提前到今天')
  await load()
}

async function onComplete() {
  const setLogs = []
  for (const ex of dash.value.todaySession.exercises) {
    (logsForm[ex.id] || []).forEach((row, i) => {
      if (row.reps !== '' && row.reps != null) {
        setLogs.push({
          exerciseId: ex.id,
          setNo: i + 1,
          weightKg: row.weightKg === '' ? 0 : Number(row.weightKg),
          reps: Number(row.reps)
        })
      }
    })
  }
  if (setLogs.length === 0) {
    await showConfirmDialog({
      title: '没有填写任何动作记录',
      message: '不记录重量和次数直接标记完成吗？'
    })
  }
  await api.complete(dash.value.todaySession.id, setLogs)
  showSuccessToast('训练完成，干得漂亮！')
  await load()
}

async function toggleMeal(m) {
  const target = !m.checked
  await api.checkMeal(dash.value.date, m.mealType, target)
  m.checked = target
}
</script>

<style scoped>
.today { padding-bottom: 16px; }
.alert {
  margin: 12px 16px 0;
  padding: 12px 14px;
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.5;
}
.alert-danger { background: #fde2e2; color: #c0392b; font-weight: 600; }
.alert-info { background: #e8f3ff; color: #1971c2; }
.alert-success { background: #e6f9ee; color: #0f9d58; }
.alert-rest { background: #f0f0f0; color: #666; }
.block { margin-top: 12px; }
.block-title { font-weight: 600; font-size: 15px; }
.status-tag { margin-left: 8px; }
.progress-text { color: #07c160; font-weight: 600; }
.progress-bar { padding: 0 16px 14px; }
.ex-title { font-size: 14px; font-weight: 500; }
.ex-sub { font-size: 12px; color: #969799; margin-top: 2px; }
.set-row { display: flex; align-items: center; gap: 8px; margin-bottom: 6px; }
.set-no { font-size: 13px; color: #646566; white-space: nowrap; width: 52px; }
.set-input { flex: 1; padding: 4px 8px; background: #f7f8fa; border-radius: 6px; }
.unit { font-size: 12px; color: #969799; }
.btn-area { padding: 12px 16px 16px; }
.meal-done { text-decoration: line-through; color: #969799; }
.kcal { font-size: 12px; color: #ff976a; margin-left: 4px; }
.footer-tip { text-align: center; color: #969799; font-size: 13px; margin-top: 16px; }
.postpone-list { padding-bottom: 16px; }
</style>
