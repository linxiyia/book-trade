<template>
  <div class="book-detail-page">
    <div class="container">
      <!-- Loading Skeleton -->
      <template v-if="loading">
        <div class="detail-skeleton">
          <el-skeleton animated>
            <template #template>
              <div class="skeleton-layout">
                <el-skeleton-item variant="image" style="width:360px;height:420px;border-radius:8px" />
                <div class="skeleton-info">
                  <el-skeleton-item variant="text" style="width:70%" />
                  <el-skeleton-item variant="text" style="width:40%" />
                  <el-skeleton-item variant="text" style="width:50%" />
                  <el-skeleton-item variant="text" style="width:100%" />
                  <el-skeleton-item variant="text" style="width:100%" />
                  <el-skeleton-item variant="text" style="width:60%" />
                </div>
              </div>
            </template>
          </el-skeleton>
        </div>
      </template>

      <!-- Content -->
      <template v-else-if="book">
        <div class="detail-layout">
          <!-- Left: Cover -->
          <div class="detail-cover">
            <img
              v-if="book.coverImage"
              :src="book.coverImage"
              :alt="book.title"
              class="cover-large"
            />
            <div v-else class="cover-large-placeholder">
              <el-icon :size="64"><Picture /></el-icon>
              <span>暂无图片</span>
            </div>
          </div>

          <!-- Right: Info -->
          <div class="detail-info">
            <!-- Status Tag -->
            <div class="status-row">
              <el-tag
                v-if="book.status === 0"
                type="info"
                size="large"
              >已下架</el-tag>
              <el-tag
                v-else-if="book.status === 2"
                type="warning"
                size="large"
              >已售出</el-tag>
              <el-tag
                v-else
                type="success"
                size="large"
              >在售</el-tag>
            </div>

            <h1 class="book-title">{{ book.title }}</h1>

            <!-- Price -->
            <div class="detail-price">
              <span class="price-main">{{ formatPrice(book.sellingPrice) }}</span>
              <span v-if="book.originalPrice" class="price-line-through">{{ formatPrice(book.originalPrice) }}</span>
            </div>

            <!-- Meta info -->
            <div class="detail-meta">
              <div v-if="book.author" class="meta-item">
                <span class="meta-label">作者</span>
                <span class="meta-value">{{ book.author }}</span>
              </div>
              <div v-if="book.isbn" class="meta-item">
                <span class="meta-label">ISBN</span>
                <span class="meta-value">{{ book.isbn }}</span>
              </div>
              <div v-if="book.categoryName" class="meta-item">
                <span class="meta-label">分类</span>
                <el-tag size="small" type="primary" effect="plain">{{ book.categoryName }}</el-tag>
              </div>
              <div v-if="book.location" class="meta-item">
                <span class="meta-label">地点</span>
                <span class="meta-value">
                  <el-icon :size="14"><Location /></el-icon>
                  {{ book.location }}
                </span>
              </div>
              <div class="meta-item">
                <span class="meta-label">发布时间</span>
                <span class="meta-value">{{ formatDate(book.createTime) }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">浏览次数</span>
                <span class="meta-value">
                  <el-icon :size="14"><View /></el-icon>
                  {{ book.viewCount || 0 }}
                </span>
              </div>
            </div>

            <!-- Seller info -->
            <div class="seller-card" v-if="book.sellerName">
              <el-avatar :size="40" :icon="User" />
              <div class="seller-info-text">
                <span class="seller-name">{{ book.sellerName }}</span>
                <span class="seller-label">卖家</span>
              </div>
            </div>

            <!-- Description -->
            <div v-if="book.description" class="detail-desc">
              <h3>书籍描述</h3>
              <p>{{ book.description }}</p>
            </div>

            <!-- Actions -->
            <div class="detail-actions">
              <!-- Owner actions -->
              <template v-if="userStore.userId && book.sellerId === userStore.userId">
                <el-button
                  type="primary"
                  @click="goEdit"
                  :icon="Edit"
                >编辑</el-button>
                <el-button
                  :type="book.status === 1 ? 'warning' : 'success'"
                  @click="toggleStatus"
                  :loading="statusLoading"
                >
                  {{ book.status === 1 ? '下架' : '上架' }}
                </el-button>
              </template>

              <!-- Buyer actions (only when in-sale) -->
              <template v-if="book.status === 1 && (!userStore.userId || book.sellerId !== userStore.userId)">
                <el-button
                  type="primary"
                  size="large"
                  @click="handleBuyNow"
                  :loading="buyLoading"
                >立即购买</el-button>
                <el-button
                  size="large"
                  @click="handleAddToCart"
                  :loading="cartLoading"
                  :icon="ShoppingCart"
                >加入购物车</el-button>
                <el-button
                  type="success"
                  size="large"
                  @click="handleContactSeller"
                  :loading="chatLoading"
                  :icon="ChatLineSquare"
                >联系卖家</el-button>
              </template>

              <!-- Contact seller when book is not in-sale but user is logged in -->
              <template v-if="book.status !== 1 && userStore.userId && book.sellerId !== userStore.userId">
                <el-button
                  type="success"
                  size="large"
                  @click="handleContactSeller"
                  :loading="chatLoading"
                  :icon="ChatLineSquare"
                >联系卖家</el-button>
              </template>

              <!-- Not logged in -->
              <template v-if="!userStore.isLoggedIn">
                <el-button
                  type="primary"
                  size="large"
                  @click="router.push('/login')"
                >登录后购买</el-button>
              </template>
            </div>
          </div>
        </div>
      </template>

      <!-- Not found -->
      <el-empty
        v-else
        description="书籍不存在或已下架"
        :image-size="160"
      >
        <el-button type="primary" @click="router.push('/')">返回首页</el-button>
      </el-empty>
    </div>

    <!-- Buy success dialog -->
    <el-dialog
      v-model="buyDialogVisible"
      title="购买成功"
      width="420px"
      center
    >
      <div class="buy-success-content">
        <el-icon :size="48" color="#67c23a"><SuccessFilled /></el-icon>
        <p>订单已创建，请前往订单页面查看详情</p>
      </div>
      <template #footer>
        <el-button @click="router.push('/profile/orders')" type="primary">查看订单</el-button>
        <el-button @click="buyDialogVisible = false">继续浏览</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Picture, User, Location, View, Edit, ShoppingCart, SuccessFilled, ChatLineSquare } from '@element-plus/icons-vue'
import { getBookDetail, changeBookStatus } from '@/api/book'
import { createOrder } from '@/api/order'
import { startConversation } from '@/api/chat'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { formatPrice, formatDate } from '@/utils/format'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const book = ref(null)
const loading = ref(true)
const statusLoading = ref(false)
const buyLoading = ref(false)
const cartLoading = ref(false)
const chatLoading = ref(false)
const buyDialogVisible = ref(false)

async function fetchBook() {
  loading.value = true
  try {
    const id = route.params.id
    book.value = await getBookDetail(id)
  } catch {
    book.value = null
  } finally {
    loading.value = false
  }
}

function goEdit() {
  router.push(`/publish/${book.value.id}`)
}

async function toggleStatus() {
  if (!book.value) return
  const newStatus = book.value.status === 1 ? 0 : 1
  const actionText = newStatus === 0 ? '下架' : '上架'
  try {
    await ElMessageBox.confirm(`确定要${actionText}这本书吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  statusLoading.value = true
  try {
    await changeBookStatus(book.value.id, newStatus)
    book.value.status = newStatus
    ElMessage.success(`${actionText}成功`)
  } catch {
    // error handled by interceptor
  } finally {
    statusLoading.value = false
  }
}

async function handleBuyNow() {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  if (!book.value) return
  try {
    await ElMessageBox.confirm(
      `确定以 ${formatPrice(book.value.sellingPrice)} 购买《${book.value.title}》吗？`,
      '确认购买',
      {
        confirmButtonText: '确认购买',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
  } catch {
    return
  }
  buyLoading.value = true
  try {
    await createOrder({ bookId: book.value.id })
    book.value.status = 2
    buyDialogVisible.value = true
  } catch {
    // error handled by interceptor
  } finally {
    buyLoading.value = false
  }
}

async function handleAddToCart() {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  if (!book.value) return
  cartLoading.value = true
  try {
    await cartStore.addToCart(book.value.id)
    ElMessage.success('已加入购物车')
  } catch {
    // error handled by interceptor
  } finally {
    cartLoading.value = false
  }
}

async function handleContactSeller() {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  if (!book.value) return
  chatLoading.value = true
  try {
    await startConversation(book.value.id, book.value.sellerId)
    ElMessage.success('已开启对话')
    router.push('/profile/chat')
  } catch {
    // error handled by interceptor
  } finally {
    chatLoading.value = false
  }
}

onMounted(() => {
  fetchBook()
})
</script>

<style scoped>
.book-detail-page {
  padding: 20px 0 40px;
}

/* Skeleton */
.skeleton-layout {
  display: flex;
  gap: 40px;
}
.skeleton-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding-top: 10px;
}

/* Layout */
.detail-layout {
  display: flex;
  gap: 40px;
  background: var(--color-bg-white);
  border-radius: var(--radius-base);
  padding: 32px;
  box-shadow: var(--shadow-base);
}

/* Cover */
.detail-cover {
  flex-shrink: 0;
  width: 360px;
}
.cover-large {
  width: 100%;
  height: auto;
  max-height: 480px;
  object-fit: contain;
  border-radius: var(--radius-base);
  background: var(--color-bg);
}
.cover-large-placeholder {
  width: 100%;
  height: 420px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: var(--color-bg);
  border-radius: var(--radius-base);
  color: var(--color-text-placeholder);
  gap: 12px;
}

/* Info */
.detail-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-width: 0;
}

.status-row {
  margin-bottom: 4px;
}

.book-title {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1.4;
}

.detail-price {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.price-main {
  color: #f56c6c;
  font-size: 32px;
  font-weight: 700;
}

.price-line-through {
  color: var(--color-text-placeholder);
  font-size: 16px;
  text-decoration: line-through;
}

/* Meta */
.detail-meta {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 16px 0;
  border-top: 1px solid var(--color-border-light);
  border-bottom: 1px solid var(--color-border-light);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
}

.meta-label {
  color: var(--color-text-secondary);
  width: 70px;
  flex-shrink: 0;
}

.meta-value {
  color: var(--color-text-primary);
  display: flex;
  align-items: center;
  gap: 4px;
}

/* Seller */
.seller-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: var(--color-bg);
  border-radius: var(--radius-base);
}

.seller-info-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.seller-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.seller-label {
  font-size: 12px;
  color: var(--color-text-secondary);
}

/* Description */
.detail-desc {
  padding-top: 4px;
}
.detail-desc h3 {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 8px;
  color: var(--color-text-primary);
}
.detail-desc p {
  font-size: 14px;
  color: var(--color-text-regular);
  line-height: 1.8;
  white-space: pre-wrap;
}

/* Actions */
.detail-actions {
  display: flex;
  gap: 12px;
  margin-top: 8px;
  flex-wrap: wrap;
}

/* Buy success dialog */
.buy-success-content {
  text-align: center;
  padding: 20px 0;
}
.buy-success-content p {
  margin-top: 16px;
  font-size: 14px;
  color: var(--color-text-regular);
}

/* Responsive */
@media (max-width: 768px) {
  .detail-layout {
    flex-direction: column;
    padding: 16px;
    gap: 20px;
  }
  .detail-cover {
    width: 100%;
    max-width: 300px;
    margin: 0 auto;
  }
  .cover-large-placeholder {
    height: 280px;
  }
  .book-title {
    font-size: 20px;
  }
  .price-main {
    font-size: 26px;
  }
}
</style>
