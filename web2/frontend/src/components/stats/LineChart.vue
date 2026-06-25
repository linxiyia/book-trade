<template>
  <div class="chart-wrapper">
    <div v-if="title" class="chart-title">{{ title }}</div>
    <div v-if="loading" class="chart-loading">
      <el-skeleton :rows="5" animated />
    </div>
    <div v-else-if="!xData || xData.length === 0" class="chart-empty">
      <el-empty description="暂无数据" :image-size="80" />
    </div>
    <div v-else ref="chartRef" class="chart-container" :style="{ height: height }"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, shallowRef, nextTick } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  title: {
    type: String,
    default: ''
  },
  xData: {
    type: Array,
    default: () => []
  },
  series: {
    type: Array,
    default: () => []
  },
  height: {
    type: String,
    default: '350px'
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const chartRef = ref(null)
const chartInstance = shallowRef(null)

function initChart() {
  if (!chartRef.value) return
  if (chartInstance.value) {
    chartInstance.value.dispose()
  }

  const instance = echarts.init(chartRef.value)
  chartInstance.value = instance

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#6a7985'
        }
      }
    },
    legend: {
      data: props.series.map(s => s.name),
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '12%',
      top: '8%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: props.xData,
      axisLabel: {
        color: '#909399'
      },
      axisLine: {
        lineStyle: {
          color: '#dcdfe6'
        }
      }
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        color: '#909399',
        formatter: (value) => {
          if (value >= 10000) return (value / 10000).toFixed(1) + 'w'
          if (value >= 1000) return (value / 1000).toFixed(1) + 'k'
          return value
        }
      },
      splitLine: {
        lineStyle: {
          color: '#f2f3f5'
        }
      }
    },
    series: props.series.map((s, idx) => ({
      name: s.name,
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      lineStyle: {
        width: 2
      },
      areaStyle: {
        opacity: 0.08
      },
      data: s.data || [],
      ...getColorConfig(idx)
    }))
  }

  instance.setOption(option)
}

function getColorConfig(index) {
  const colors = [
    { color: '#409EFF', areaColor: '#409EFF' },
    { color: '#67c23a', areaColor: '#67c23a' },
    { color: '#e6a23c', areaColor: '#e6a23c' },
    { color: '#f56c6c', areaColor: '#f56c6c' }
  ]
  const cfg = colors[index % colors.length]
  return {
    color: cfg.color,
    itemStyle: { color: cfg.color },
    areaStyle: {
      color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: cfg.areaColor + '33' },
        { offset: 1, color: cfg.areaColor + '05' }
      ])
    }
  }
}

function handleResize() {
  chartInstance.value?.resize()
}

function disposeChart() {
  if (chartInstance.value) {
    chartInstance.value.dispose()
    chartInstance.value = null
  }
}

watch(
  () => [props.xData, props.series],
  () => {
    nextTick(() => {
      if (props.xData && props.xData.length > 0) {
        initChart()
      }
    })
  },
  { deep: true }
)

onMounted(() => {
  if (props.xData && props.xData.length > 0) {
    initChart()
  }
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  disposeChart()
})
</script>

<style scoped>
.chart-wrapper {
  background: var(--color-bg-white);
  border-radius: var(--radius-base);
  padding: 20px;
  box-shadow: var(--shadow-base);
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--color-border-light);
}

.chart-container {
  width: 100%;
}

.chart-loading {
  padding: 20px 0;
}

.chart-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 200px;
}
</style>
