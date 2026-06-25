<template>
  <div class="chart-wrapper">
    <div v-if="title" class="chart-title">{{ title }}</div>
    <div v-if="loading" class="chart-loading">
      <el-skeleton :rows="5" animated />
    </div>
    <div v-else-if="!data || data.length === 0" class="chart-empty">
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
  data: {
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

const colorPalette = [
  '#409EFF', '#67c23a', '#e6a23c', '#f56c6c', '#909399',
  '#337ecc', '#529b2e', '#b88230', '#c45656', '#73767a',
  '#409EFF80', '#67c23a80', '#e6a23c80', '#f56c6c80', '#90939980'
]

function initChart() {
  if (!chartRef.value) return
  if (chartInstance.value) {
    chartInstance.value.dispose()
  }

  const instance = echarts.init(chartRef.value)
  chartInstance.value = instance

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: (params) => {
        return `${params.marker} ${params.name}: ${params.value} (${params.percent}%)`
      }
    },
    legend: {
      type: 'scroll',
      orient: 'vertical',
      right: 10,
      top: 'center',
      itemWidth: 10,
      itemHeight: 10,
      textStyle: {
        fontSize: 12,
        color: '#606266'
      }
    },
    series: [
      {
        type: 'pie',
        radius: ['45%', '72%'],
        center: ['40%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 4,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          },
          scaleSize: 6
        },
        labelLine: {
          show: false
        },
        data: props.data.map((item, idx) => ({
          name: item.name,
          value: item.value,
          itemStyle: {
            color: colorPalette[idx % colorPalette.length]
          }
        }))
      }
    ]
  }

  instance.setOption(option)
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
  () => props.data,
  () => {
    nextTick(() => {
      if (props.data && props.data.length > 0) {
        initChart()
      }
    })
  },
  { deep: true }
)

onMounted(() => {
  if (props.data && props.data.length > 0) {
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
