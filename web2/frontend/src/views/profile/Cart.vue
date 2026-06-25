<template>
  <div class="cart-page">
    <div class="page-card">
      <div class="card-header">
        <h3 class="card-title">购物车</h3>
        <div class="card-header-actions">
          <el-button
            v-if="list.length > 0"
            type="danger"
            size="small"
            @click="handleClear"
            :disabled="checkoutLoading"
          >
            清空购物车
          </el-button>
        </div>
      </div>

      <!-- Loading -->
      <el-skeleton v-if="loading" :rows="6" animated />

      <!-- Empty -->
      <el-empty v-else-if="list.length === 0" description="购物车是空的，去逛逛吧" :image-size="100">
        <el-button type="primary" @click="$router.push('/')">去逛逛</el-button>
      </el-empty>

      <!-- Cart List -->
      <template v-else>
        <div class="cart-list">
          <div
            v-for="item in list"
            :key="item.id"
            class="cart-item"
          >
            <el-checkbox
              v-model="item.checked"
              class="cart-checkbox"
              @change="updateSelection"
            />

            <!-- Book Cover -->
            <div class="cart-cover" @click="$router.push(`/books/${item.bookId}`)">
              <el-image
                v-if="item.bookCover"
                :src="item.bookCover"
                fit="cover"
                class="cover-img"
              />
              <div v-else class="cover-placeholder">
                <el-icon :size="28"><Picture /></el-icon>
              </div>
            </div>

            <!-- Info -->
            <div class="cart-info" @click="$router.push(`/books/${item.bookId}`)">
              <div class="cart-title">{{ item.bookTitle || '未知书籍' }}</div>
              <div class="cart-meta">
                <span>卖家：{{ item.sellerName || '匿名' }}</span>
                <span>{{ formatTime(item.createTime) }}</span>
              </div>
            </div>

            <!-- Price -->
            <div class="cart-price">
              {{ formatPrice(item.sellingPrice) }}
            </div>

            <!-- Delete -->
            <el-button
              type="danger"
              size="small"
              text
              @click="handleDeleteItem(item)"
              :disabled="checkoutLoading"
            >
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>

        <!-- Bottom Bar -->
        <div class="cart-bottom">
          <div class="bottom-left">
            <el-checkbox
              v-model="allChecked"
              :indeterminate="isIndeterminate"
              @change="handleSelectAll"
            >
              全选
            </el-checkbox>
          </div>
          <div class="bottom-right">
            <span class="selected-info">
              已选 <strong>{{ selectedItems.length }}</strong> 件，合计：
            </span>
            <span class="total-price">{{ formatPrice(totalPrice) }}</span>
            <el-button
              type="primary"
              size="large"
              @click="handleCheckout"
              :loading="checkoutLoading"
              :disabled="selectedItems.length === 0"
            >
              结算
            </el-button>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Delete, Picture } from '@element-plus/icons-vue'
import { useCartStore } from '@/stores/cart'
import { createOrder } from '@/api/order'
import { formatPrice, formatTime } from '@/utils/format'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const cartStore = useCartStore()

const loading = ref(false)
const checkoutLoading = ref(false)
const list = ref([])
const allChecked = ref(false)

const selectedItems = computed(() => list.value.filter(item => item.checked))

const totalPrice = computed(() => {
  return selectedItems.value.reduce((sum, item) => {
    const price = item.sellingPrice || 0
    return sum + Number(price)
  }, 0)
})

const isIndeterminate = computed(() => {
  const checkedCount = selectedItems.value.length
  return checkedCount > 0 && checkedCount < list.value.length
})

function updateSelection() {
  allChecked.value = list.value.length > 0 && list.value.every(item => item.checked)
}

function handleSelectAll(val) {
  list.value.forEach(item => {
    item.checked = val
  })
}

async function fetchCart() {
  loading.value = true
  try {
    await cartStore.fetchCart()
    // Map cart store items to local reactive list with checked state
    list.value = (cartStore.items || []).map(item => ({
      ...item,
      checked: false
    }))
    allChecked.value = false
  } catch {
    list.value = []
  } finally {
    loading.value = false
  }
}

async function handleDeleteItem(item) {
  try {
    await cartStore.removeFromCart(item.id)
    list.value = list.value.filter(i => i.id !== item.id)
    updateSelection()
    ElMessage.success('已删除')
  } catch {
    // error handled by interceptor
  }
}

async function handleClear() {
  try {
    await ElMessageBox.confirm('确定要清空购物车吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }

  try {
    await cartStore.clearCart()
    list.value = []
    allChecked.value = false
    ElMessage.success('购物车已清空')
  } catch {
    // error handled by interceptor
  }
}

async function handleCheckout() {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请选择要结算的书籍')
    return
  }

  checkoutLoading.value = true
  try {
    // Create order for each selected item
    for (const item of selectedItems.value) {
      const bookId = item.bookId || item.book?.id
      if (!bookId) continue
      await createOrder({ bookId })
    }

    // Remove checked-out items from cart (already ordered)
    for (const item of selectedItems.value) {
      try {
        await cartStore.removeFromCart(item.id)
      } catch {
        // ignore individual remove errors
      }
    }

    list.value = list.value.filter(item => !item.checked)
    allChecked.value = false
    ElMessage.success('结算成功，请前往订单页面查看')
    router.push('/profile/orders')
  } catch {
    // error handled by interceptor
  } finally {
    checkoutLoading.value = false
  }
}

onMounted(() => {
  fetchCart()
})
</script>

<style scoped>
.cart-page {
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

.card-header-actions {
  display: flex;
  gap: 8px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
}

/* Cart List */
.cart-list {
  display: flex;
  flex-direction: column;
}

.cart-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px solid var(--color-border-light);
}

.cart-item:last-child {
  border-bottom: none;
}

.cart-checkbox {
  flex-shrink: 0;
}

.cart-cover {
  width: 64px;
  height: 84px;
  border-radius: var(--radius-small);
  overflow: hidden;
  cursor: pointer;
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

.cart-info {
  flex: 1;
  min-width: 0;
  cursor: pointer;
}

.cart-title {
  font-size: 15px;
  font-weight: 500;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 6px;
}

.cart-title:hover {
  color: var(--color-primary);
}

.cart-meta {
  font-size: 12px;
  color: var(--color-text-secondary);
  display: flex;
  gap: 16px;
}

.cart-price {
  font-size: 18px;
  font-weight: 600;
  color: #f56c6c;
  flex-shrink: 0;
  white-space: nowrap;
}

/* Bottom Bar */
.cart-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 16px;
  margin-top: 16px;
  border-top: 1px solid var(--color-border-light);
}

.bottom-left {
  flex-shrink: 0;
}

.bottom-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.selected-info {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.total-price {
  font-size: 22px;
  font-weight: 700;
  color: #f56c6c;
}

@media (max-width: 768px) {
  .page-card {
    padding: 16px;
  }

  .cart-item {
    flex-wrap: wrap;
    gap: 10px;
    padding: 12px 0;
  }

  .cart-price {
    font-size: 16px;
  }

  .cart-bottom {
    flex-direction: column;
    gap: 12px;
  }

  .bottom-right {
    flex-wrap: wrap;
    justify-content: flex-end;
    width: 100%;
  }

  .total-price {
    font-size: 18px;
  }
}
</style>
