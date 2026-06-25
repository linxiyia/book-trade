<template>
  <div class="admin-dashboard">
    <!-- Stat Cards -->
    <el-row :gutter="20" class="stat-row">
      <el-col :xs="24" :sm="12" :md="8" :lg="4">
        <el-card shadow="hover" class="stat-card stat-card--users">
          <div class="stat-inner">
            <div class="stat-icon stat-icon--users">
              <el-icon :size="32"><UserFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">用户总数</div>
              <div class="stat-value">{{ overview.totalUsers ?? '-' }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="8" :lg="4">
        <el-card shadow="hover" class="stat-card stat-card--books">
          <div class="stat-inner">
            <div class="stat-icon stat-icon--books">
              <el-icon :size="32"><Reading /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">书籍总数</div>
              <div class="stat-value">{{ overview.totalBooks ?? '-' }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="8" :lg="4">
        <el-card shadow="hover" class="stat-card stat-card--orders">
          <div class="stat-inner">
            <div class="stat-icon stat-icon--orders">
              <el-icon :size="32"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">订单总数</div>
              <div class="stat-value">{{ overview.totalOrders ?? '-' }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="8" :lg="4">
        <el-card shadow="hover" class="stat-card stat-card--revenue">
          <div class="stat-inner">
            <div class="stat-icon stat-icon--revenue">
              <el-icon :size="32"><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">平台收入</div>
              <div class="stat-value">{{ formatPrice(overview.totalRevenue) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="8" :lg="4">
        <el-card shadow="hover" class="stat-card stat-card--active">
          <div class="stat-inner">
            <div class="stat-icon stat-icon--active">
              <el-icon :size="32"><Switch /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">今日活跃</div>
              <div class="stat-value">{{ overview.activeUsersToday ?? '-' }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Loading skeleton for cards -->
    <el-row v-if="loading" :gutter="20" class="stat-row">
      <el-col v-for="i in 5" :key="i" :xs="24" :sm="12" :md="8" :lg="4">
        <el-card shadow="hover" class="stat-card">
          <el-skeleton animated>
            <template #template>
              <div style="padding: 10px 0">
                <el-skeleton-item variant="text" style="width: 60%" />
                <el-skeleton-item variant="text" style="width: 40%; margin-top: 12px" />
              </div>
            </template>
          </el-skeleton>
        </el-card>
      </el-col>
    </el-row>

    <!-- Quick Links -->
    <el-card shadow="hover" class="quick-links-card">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">快捷操作</span>
        </div>
      </template>
      <div class="quick-links">
        <el-button type="primary" @click="router.push('/admin/books')">
          <el-icon><Reading /></el-icon>
          管理书籍
        </el-button>
        <el-button type="success" @click="router.push('/admin/orders')">
          <el-icon><Document /></el-icon>
          管理订单
        </el-button>
        <el-button type="warning" @click="router.push('/admin/users')">
          <el-icon><UserFilled /></el-icon>
          管理用户
        </el-button>
        <el-button type="info" @click="router.push('/admin/stats')">
          <el-icon><TrendCharts /></el-icon>
          平台统计
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getAdminOverview } from '@/api/stats'
import { formatPrice } from '@/utils/format'

const router = useRouter()

const overview = ref({})
const loading = ref(false)

async function fetchOverview() {
  loading.value = true
  try {
    const data = await getAdminOverview()
    overview.value = data || {}
  } catch {
    overview.value = {}
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchOverview()
})
</script>

<style scoped>
.admin-dashboard {
  max-width: 1400px;
}

.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: var(--radius-base);
  transition: transform 0.2s, box-shadow 0.2s;
  cursor: pointer;
  margin-bottom: 20px;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-card);
}

.stat-card--users {
  border-top: 3px solid var(--color-primary);
}
.stat-card--books {
  border-top: 3px solid var(--color-success);
}
.stat-card--orders {
  border-top: 3px solid var(--color-warning);
}
.stat-card--revenue {
  border-top: 3px solid var(--color-danger);
}
.stat-card--active {
  border-top: 3px solid var(--color-info);
}

.stat-inner {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-icon--users {
  background-color: var(--color-primary-lighter);
  color: var(--color-primary);
}
.stat-icon--books {
  background-color: var(--color-success-light);
  color: var(--color-success);
}
.stat-icon--orders {
  background-color: var(--color-warning-light);
  color: var(--color-warning);
}
.stat-icon--revenue {
  background-color: var(--color-danger-light);
  color: var(--color-danger);
}
.stat-icon--active {
  background-color: #f0f2f5;
  color: var(--color-info);
}

.stat-info {
  flex: 1;
  min-width: 0;
}

.stat-label {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-bottom: 6px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
}

/* Quick Links */
.quick-links-card {
  border-radius: var(--radius-base);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-header-title {
  font-size: 16px;
  font-weight: 600;
}

.quick-links {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}
</style>
