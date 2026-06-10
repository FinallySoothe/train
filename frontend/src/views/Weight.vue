<template>
  <div class="weight">
    <van-nav-bar title="体重记录" />

    <van-cell-group inset class="block">
      <van-field v-model="form.date" label="日期" type="date" />
      <van-field v-model="form.weightKg" label="体重(kg)" type="number" placeholder="如 56.5" />
      <div class="btn-area">
        <van-button type="primary" block round @click="onSubmit">记录体重</van-button>
      </div>
    </van-cell-group>

    <van-cell-group inset class="block">
      <div ref="chartEl" class="chart"></div>
    </van-cell-group>

    <van-cell-group inset class="block" v-if="chart">
      <van-cell title="里程碑" />
      <van-cell v-for="m in chart.milestones" :key="m.label" :title="m.label"
        :value="`${m.targetKg} kg`" />
    </van-cell-group>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { showSuccessToast } from 'vant'
import * as echarts from 'echarts'
import { api, fmtDate } from '../api'

const chartEl = ref(null)
const chart = ref(null)
const form = reactive({ date: fmtDate(new Date()), weightKg: '' })

let chartIns = null

async function load() {
  chart.value = await api.weights()
  render()
}

function render() {
  if (!chartEl.value || !chart.value) return
  if (!chartIns) chartIns = echarts.init(chartEl.value)
  const points = chart.value.records.map(r => [r.date, Number(r.weightKg)])
  chartIns.setOption({
    grid: { left: 44, right: 20, top: 30, bottom: 30 },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'time', axisLabel: { formatter: '{M}/{d}' } },
    yAxis: {
      type: 'value', min: 50, max: 70,
      axisLabel: { formatter: '{value}kg' }
    },
    series: [{
      name: '体重',
      type: 'line',
      smooth: true,
      symbolSize: 7,
      data: points,
      lineStyle: { width: 3, color: '#07c160' },
      itemStyle: { color: '#07c160' },
      markLine: {
        symbol: 'none',
        data: [{
          yAxis: Number(chart.value.targetKg),
          lineStyle: { color: '#ee0a24', type: 'dashed' },
          label: { formatter: '目标 65kg', position: 'insideEndTop', color: '#ee0a24' }
        }]
      }
    }]
  })
}

async function onSubmit() {
  await api.addWeight(form.date, Number(form.weightKg))
  showSuccessToast('已记录')
  form.weightKg = ''
  await load()
}

function onResize() {
  chartIns && chartIns.resize()
}

onMounted(() => {
  load()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  chartIns && chartIns.dispose()
})
</script>

<style scoped>
.block { margin-top: 12px; }
.btn-area { padding: 12px 16px 16px; }
.chart { width: 100%; height: 260px; }
</style>
