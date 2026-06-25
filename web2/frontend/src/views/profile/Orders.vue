<template>
  <div class="orders-page">
    <div class="page-card">
      <div class="card-header">
        <h3 class="card-title">我的订单</h3>
      </div>

      <!-- Role Tabs -->
      <el-tabs v-model="activeRole" @tab-change="handleRoleChange">
        <el-tab-pane label="我买到的" name="buyer" />
        <el-tab-pane label="我卖出的" name="seller" />
      </el-tabs>

      <!-- Status Tabs -->
      <el-tabs v-model="activeStatus" @tab-change="handleStatusChange">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="待确认" name="0" />
        <el-tab-pane label="已确认" name="1" />
        <el-tab-pane label="已完成" name="2" />
        <el-tab-pane label="已取消" name="3" />
      </el-tabs>

      <!-- Loading -->
      <el-skeleton v-if="loading" :rows="6" animated />

      <!-- Empty -->
      <el-empty v-else-if="list.length === 0" description="暂无订单" :image-size="80" />

      <!-- Order List -->
      <template v-else>
        <div class="order-list">
          <div
            v-for="order in list"
            :key="order.id"
            class="order-card"
            @click="openDetail(order)"
          >
            <div class="order-header">
              <span class="order-no">订单号：{{ order.orderNo }}</span>
              <el-tag :type="getOrderStatusType(order.status)" size="small">
                {{ getOrderStatusText(order.status) }}
              </el-tag>
            </div>

            <div class="order-body">
              <div class="order-cover">
                <el-image
                  v-if="order.bookCover"
                  :src="order.bookCover"
                  fit="cover"
                  class="cover-img"
                />
                <div v-else class="cover-placeholder">
                  <el-icon :size="28"><Picture /></el-icon>
                </div>
              </div>
              <div class="order-info">
                <div class="order-title">
                  {{ order.bookTitle || '未知书籍' }}
                </div>
                <div class="order-meta">
                  <span>
                    {{ activeRole === 'buyer' ? '卖家' : '买家' }}：
                    {{ activeRole === 'buyer' ? (order.sellerName || '--') : (order.buyerName || '--') }}
                  </span>
                  <span>{{ formatDate(order.createTime) }}</span>
                </div>
              </div>
              <div class="order-amount">
                {{ formatPrice(order.amount) }}
              </div>
            </div>

            <div class="order-actions" @click.stop>
              <!-- Buyer actions -->
              <template v-if="activeRole === 'buyer'">
                <el-button
                  v-if="order.status === 0"
                  type="danger"
                  size="small"
                  @click="handleCancel(order.id)"
                >
                  取消订单
                </el-button>
                <el-button
                  v-if="order.status === 1"
                  type="success"
                  size="small"
                  @click="handleComplete(order.id)"
                >
                  确认完成
                </el-button>
              </template>

              <!-- Seller actions -->
              <template v-if="activeRole === 'seller'">
                <el-button
                  v-if="order.status === 0"
                  type="primary"
                  size="small"
                  @click="handleConfirm(order.id)"
                >
                  确认交易
                </el-button>
                <el-button
                  v-if="order.status === 0"
                  type="danger"
                  size="small"
                  @click="handleCancel(order.id)"
                >
                  取消订单
                </el-button>
                <el-button
                  v-if="order.status === 1"
                  type="success"
                  size="small"
                  @click="handleComplete(order.id)"
                >
                  确认完成
                </el-button>
              </template>
            </div>
          </div>
        </div>

        <!-- Pagination -->
        <div class="pagination-wrap">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            :total="total"
            layout="total, sizes, prev, pager, next"
            @current-change="fetchOrders"
            @size-change="fetchOrders"
          />
        </div>
      </template>
    </div>

    <!-- Order Detail Dialog -->
    <el-dialog
      v-model="detailVisible"
      title="订单详情"
      width="560px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <template v-if="currentOrder">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号" :span="2">
            {{ currentOrder.orderNo }}
          </el-descriptions-item>
          <el-descriptions-item label="书籍名称" :span="2">
            {{ currentOrder.bookTitle || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="金额">
            {{ formatPrice(currentOrder.amount) }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getOrderStatusType(currentOrder.status)" size="small">
              {{ getOrderStatusText(currentOrder.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="买家">
            {{ currentOrder.buyerName || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="卖家">
            {{ currentOrder.sellerName || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="2">
            {{ formatDate(currentOrder.createTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="成交时间" :span="2">
            {{ currentOrder.completeTime ? formatDate(currentOrder.completeTime) : '--' }}
          </el-descriptions-item>
          <el-descriptions-item v-if="currentOrder.remark" label="备注" :span="2">
            {{ currentOrder.remark }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- Action buttons inside detail dialog -->
        <div class="detail-actions">
          <template v-if="activeRole === 'buyer'">
            <el-button
              v-if="currentOrder.status === 0"
              type="danger"
              @click="handleCancel(currentOrder.id); detailVisible = false"
            >
              取消订单
            </el-button>
            <el-button
              v-if="currentOrder.status === 1"
              type="success"
              @click="handleComplete(currentOrder.id); detailVisible = false"
            >
              确认完成
            </el-button>
          </template>
          <template v-if="activeRole === 'seller'">
            <el-button
              v-if="currentOrder.status === 0"
              type="primary"
              @click="handleConfirm(currentOrder.id); detailVisible = false"
            >
              确认交易
            </el-button>
            <el-button
              v-if="currentOrder.status === 0"
              type="danger"
              @click="handleCancel(currentOrder.id); detailVisible = false"
            >
              取消订单
            </el-button>
            <el-button
              v-if="currentOrder.status === 1"
              type="success"
              @click="handleComplete(currentOrder.id); detailVisible = false"
            >
              确认完成
            </el-button>
          </template>
          <el-button @click="detailVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Picture } from '@element-plus/icons-vue'
import { getOrders, getOrderDetail, confirmOrder, completeOrder, cancelOrder } from '@/api/order'
import { formatPrice, formatDate, getOrderStatusText, getOrderStatusType } from '@/utils/format'
import { ElMessage, ElMessageBox } from 'element-plus'

const activeRole = ref('buyer')
const activeStatus = ref('all')
const list = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const detailVisible = ref(false)
const currentOrder = ref(null)

function handleRoleChange() {
  currentPage.value = 1
  fetchOrders()
}

function handleStatusChange() {
  currentPage.value = 1
  fetchOrders()
}

async function fetchOrders() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      role: activeRole.value
    }
    if (activeStatus.value !== 'all') {
      params.status = Number(activeStatus.value)
    }
    const data = await getOrders(params)
    list.value = data.records || []
    total.value = data.total || 0
  } catch {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function openDetail(order) {
  try {
    currentOrder.value = await getOrderDetail(order.id)
    detailVisible.value = true
  } catch {
    // fall back to list data
    currentOrder.value = order
    detailVisible.value = true
  }
}

async function handleConfirm(id) {
  try {
    await ElMessageBox.confirm('确定要确认该交易吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
  } catch {
    return
  }

  try {
    await confirmOrder(id)
    ElMessage.success('交易已确认')
    await fetchOrders()
    if (detailVisible.value && currentOrder.value?.id === id) {
      detailVisible.value = false
    }
  } catch {
    // error handled by interceptor
  }
}

async function handleComplete(id) {
  try {
    await ElMessageBox.confirm('确定该订单已交易完成吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
  } catch {
    return
  }

  try {
    await completeOrder(id)
    ElMessage.success('订单已完成')
    await fetchOrders()
    if (detailVisible.value && currentOrder.value?.id === id) {
      detailVisible.value = false
    }
  } catch {
    // error handled by interceptor
  }
}

async function handleCancel(id) {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }

  try {
    await cancelOrder(id)
    ElMessage.success('订单已取消')
    await fetchOrders()
    if (detailVisible.value && currentOrder.value?.id === id) {
      detailVisible.value = false
    }
  } catch {
    // error handled by interceptor
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.orders-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-card {
  background: var(--color-bg-white);
  border-radius: var(--radius-base);
  padding: 24px;
  box-shadow: var(--shadow-base);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--color-border-light);
  margin-bottom: 20px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
}

/* Order List */
.order-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-card {
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-base);
  padding: 16px;
  cursor: pointer;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.order-card:hover {
  border-color: var(--color-primary);
  box-shadow: var(--shadow-base);
}

.order-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  padding-bottom: 10px;
  border-bottom: 1px dashed var(--color-border-light);
}

.order-no {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.order-body {
  display: flex;
  align-items: center;
  gap: 14px;
}

.order-cover {
  width: 56px;
  height: 74px;
  border-radius: var(--radius-small);
  overflow: hidden;
  flex-shrink: 0;
  background: var(--color-bg);
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-img {
  width: 100%;
  height: 100%;
}

.cover-placeholder {
  color: var(--color-text-placeholder);
}

.order-info {
  flex: 1;
  min-width: 0;
}

.order-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 6px;
}

.order-meta {
  font-size: 12px;
  color: var(--color-text-secondary);
  display: flex;
  gap: 16px;
}

.order-amount {
  font-size: 18px;
  font-weight: 600;
  color: #f56c6c;
  flex-shrink: 0;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid var(--color-border-light);
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* Detail */
.detail-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 20px;
}

@media (max-width: 768px) {
  .page-card {
    padding: 12px;
  }

  .order-body {
    flex-wrap: wrap;
  }

  .order-amount {
    font-size: 16px;
  }
}
</style>
