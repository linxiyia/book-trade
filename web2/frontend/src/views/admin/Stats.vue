<template>
  <div class="admin-stats">
    <!-- Year Selector -->
    <el-card shadow="hover" class="year-card">
      <div class="year-selector">
        <span class="year-label">统计年份：</span>
        <el-select v-model="selectedYear" placeholder="请选择年份" @change="onYearChange">
          <el-option
            v-for="year in yearOptions"
            :key="year"
            :label="year + '年'"
            :value="year"
          />
        </el-select>
      </div>
    </el-card>

    <!-- Charts Row 1: Two Line Charts -->
    <el-row :gutter="20" class="charts-row">
      <el-col :xs="24" :lg="12">
        <LineChart
          title="月度交易金额趋势"
          :x-data="transactionXData"
          :series="transactionSeries"
          :loading="loadingTransactions"
          height="380px"
        />
      </el-col>
      <el-col :xs="24" :lg="12">
        <LineChart
          title="月度用户注册趋势"
          :x-data="usersXData"
          :series="usersSeries"
          :loading="loadingUsers"
          height="380px"
        />
      </el-col>
    </el-row>

    <!-- Charts Row 2: Pie Chart -->
    <el-row :gutter="20" class="charts-row">
      <el-col :xs="24" :md="12">
        <PieChart
          title="书籍分类分布"
          :data="categoryData"
          :loading="loadingCategories"
          height="400px"
        />
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getAdminTransactions, getAdminCategories, getAdminUsersStats } from '@/api/stats'
import LineChart from '@/components/stats/LineChart.vue'
import PieChart from '@/components/stats/PieChart.vue'

// Year
const currentYear = new Date().getFullYear()
const selectedYear = ref(currentYear)

const yearOptions = computed(() => {
  const years = []
  for (let y = currentYear; y >= currentYear - 5; y--) {
    years.push(y)
  }
  return years
})

// Transactions chart
const loadingTransactions = ref(false)
const transactionXData = ref([])
const transactionSeries = ref([])

// Users chart
const loadingUsers = ref(false)
const usersXData = ref([])
const usersSeries = ref([])

// Categories chart
const loadingCategories = ref(false)
const categoryData = ref([])

async function fetchTransactions() {
  loadingTransactions.value = true
  try {
    const data = await getAdminTransactions(selectedYear.value)
    // Handle both array and object formats
    if (Array.isArray(data)) {
      // [{ name: '1月', value: 100, count: 5 }, ...] or [{ month: 1, amount: 100 }, ...]
      const firstItem = data[0] || {}
      if (firstItem.name !== undefined) {
        transactionXData.value = data.map(item => item.name)
        transactionSeries.value = [{ name: '交易金额', data: data.map(item => Number(item.value || item.amount || 0)) }]
      } else if (firstItem.month !== undefined) {
        const monthlyAmounts = new Array(12).fill(0)
        data.forEach(item => {
          const idx = Number(item.month) - 1
          if (idx >= 0 && idx < 12) monthlyAmounts[idx] = Number(item.amount || item.value || 0)
        })
        transactionXData.value = ['1月','2月','3月','4月','5月','6月','7月','8月','9月','10月','11月','12月']
        transactionSeries.value = [{ name: '交易金额', data: monthlyAmounts }]
      } else {
        transactionXData.value = []
        transactionSeries.value = []
      }
    } else if (data && data.months) {
      // { months: ['1月', ...], amounts: [100, ...] }
      transactionXData.value = data.months || []
      transactionSeries.value = [{ name: '交易金额', data: data.amounts || [] }]
    } else {
      transactionXData.value = []
      transactionSeries.value = []
    }
  } catch {
    transactionXData.value = []
    transactionSeries.value = []
  } finally {
    loadingTransactions.value = false
  }
}

async function fetchUsersStats() {
  loadingUsers.value = true
  try {
    const data = await getAdminUsersStats(selectedYear.value)
    // Handle both array and object formats
    if (Array.isArray(data)) {
      const firstItem = data[0] || {}
      if (firstItem.name !== undefined) {
        usersXData.value = data.map(item => item.name)
        usersSeries.value = [{ name: '注册用户', data: data.map(item => Number(item.value || item.count || 0)) }]
      } else if (firstItem.month !== undefined) {
        const monthlyCounts = new Array(12).fill(0)
        data.forEach(item => {
          const idx = Number(item.month) - 1
          if (idx >= 0 && idx < 12) monthlyCounts[idx] = Number(item.count || item.value || 0)
        })
        usersXData.value = ['1月','2月','3月','4月','5月','6月','7月','8月','9月','10月','11月','12月']
        usersSeries.value = [{ name: '注册用户', data: monthlyCounts }]
      } else {
        usersXData.value = []
        usersSeries.value = []
      }
    } else if (data && data.months) {
      // { months: ['1月', ...], counts: [10, ...] }
      usersXData.value = data.months || []
      usersSeries.value = [{ name: '注册用户', data: data.counts || [] }]
    } else {
      usersXData.value = []
      usersSeries.value = []
    }
  } catch {
    usersXData.value = []
    usersSeries.value = []
  } finally {
    loadingUsers.value = false
  }
}

async function fetchCategories() {
  loadingCategories.value = true
  try {
    const data = await getAdminCategories()
    // Expect data: [{ name: '教材', value: 100 }, ...]
    categoryData.value = (data || []).map(item => ({
      name: item.name,
      value: item.value
    }))
  } catch {
    categoryData.value = []
  } finally {
    loadingCategories.value = false
  }
}

function onYearChange() {
  fetchTransactions()
  fetchUsersStats()
}

onMounted(() => {
  fetchTransactions()
  fetchUsersStats()
  fetchCategories()
})
</script>

<style scoped>
.admin-stats {
  max-width: 1400px;
}

.year-card {
  margin-bottom: 20px;
  border-radius: var(--radius-base);
}

.year-selector {
  display: flex;
  align-items: center;
  gap: 12px;
}

.year-label {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-regular);
}

.charts-row {
  margin-bottom: 20px;
}
</style>
