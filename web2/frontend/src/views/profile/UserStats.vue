<template>
  <div class="stats-page">
    <!-- Year Selector -->
    <div class="stats-toolbar">
      <div class="toolbar-left">
        <h3 class="page-title">数据统计</h3>
      </div>
      <div class="toolbar-right">
        <span class="year-label">年份：</span>
        <el-select v-model="selectedYear" @change="handleYearChange" style="width: 120px">
          <el-option
            v-for="year in yearOptions"
            :key="year"
            :label="String(year)"
            :value="year"
          />
        </el-select>
      </div>
    </div>

    <!-- Charts -->
    <div class="charts-grid">
      <LineChart
        title="月度交易金额"
        :x-data="transactionMonths"
        :series="transactionSeries"
        :loading="transactionLoading"
      />
      <PieChart
        title="购买分类占比"
        :data="categoryData"
        :loading="categoryLoading"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getUserTransactions, getUserCategories } from '@/api/stats'
import LineChart from '@/components/stats/LineChart.vue'
import PieChart from '@/components/stats/PieChart.vue'

const selectedYear = ref(new Date().getFullYear())
const transactionLoading = ref(false)
const categoryLoading = ref(false)
const transactionData = ref(null)
const categoryRawData = ref([])

const yearOptions = computed(() => {
  const currentYear = new Date().getFullYear()
  const years = []
  for (let y = currentYear; y >= currentYear - 5; y--) {
    years.push(y)
  }
  return years
})

const transactionMonths = computed(() => {
  return ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
})

const transactionSeries = computed(() => {
  if (!transactionData.value) return []
  const raw = transactionData.value

  let months = []
  let amounts = []

  if (Array.isArray(raw)) {
    // API returns: [{ name: '1月', value: 100, count: 5 }, ...]
    const firstItem = raw[0] || {}
    if (firstItem.name !== undefined) {
      months = raw.map(r => r.name)
      amounts = raw.map(r => Number(r.value || r.amount || 0))
    } else if (firstItem.month !== undefined) {
      months = raw.map(r => r.month)
      amounts = raw.map(r => Number(r.totalAmount || r.amount || r.value || 0))
    }
  } else if (raw && raw.months) {
    months = raw.months
    amounts = raw.amounts || []
  }

  // If months are numbers (e.g. 1, 2, 3...), build 12-month array
  const monthlyAmounts = new Array(12).fill(0)
  if (months.length > 0) {
    // Check if months are numeric or string like '1月'
    const isNumericMonth = !isNaN(Number(months[0]))
    for (let i = 0; i < months.length; i++) {
      let monthIdx
      if (isNumericMonth) {
        monthIdx = Number(months[i]) - 1
      } else {
        // Try to parse '1月' format
        const match = String(months[i]).match(/(\d+)/)
        monthIdx = match ? Number(match[1]) - 1 : i
      }
      if (monthIdx >= 0 && monthIdx < 12) {
        monthlyAmounts[monthIdx] = Number(amounts[i]) || 0
      }
    }
  }

  return [
    {
      name: '交易金额',
      data: monthlyAmounts
    }
  ]
})

const categoryData = computed(() => {
  if (!categoryRawData.value || categoryRawData.value.length === 0) return []
  const data = categoryRawData.value
  if (Array.isArray(data)) {
    return data.map(item => ({
      name: item.name || item.categoryName || '未知',
      value: Number(item.value || item.count || item.total || 0)
    }))
  }
  // If it's an object with keys
  return Object.entries(data).map(([name, value]) => ({
    name,
    value: Number(value)
  }))
})

function handleYearChange() {
  fetchTransactions()
}

async function fetchTransactions() {
  transactionLoading.value = true
  try {
    const data = await getUserTransactions(selectedYear.value)
    transactionData.value = data
  } catch {
    transactionData.value = null
  } finally {
    transactionLoading.value = false
  }
}

async function fetchCategories() {
  categoryLoading.value = true
  try {
    const data = await getUserCategories()
    categoryRawData.value = Array.isArray(data) ? data : (data.records || [])
  } catch {
    categoryRawData.value = []
  } finally {
    categoryLoading.value = false
  }
}

onMounted(() => {
  fetchTransactions()
  fetchCategories()
})
</script>

<style scoped>
.stats-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stats-toolbar {
  background: var(--color-bg-white);
  border-radius: var(--radius-base);
  padding: 16px 24px;
  box-shadow: var(--shadow-base);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.year-label {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

@media (max-width: 768px) {
  .charts-grid {
    grid-template-columns: 1fr;
  }

  .stats-toolbar {
    padding: 12px 16px;
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
}
</style>
