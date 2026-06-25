import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getCartList, addToCart as addToCartApi, removeFromCart as removeFromCartApi, clearCart as clearCartApi } from '@/api/cart'

export const useCartStore = defineStore('cart', () => {
  const items = ref([])

  const count = computed(() => items.value.length)

  async function fetchCart() {
    try {
      const data = await getCartList({ page: 1, size: 999 })
      items.value = data.records || []
    } catch {
      items.value = []
    }
  }

  async function addToCart(bookId) {
    await addToCartApi(bookId)
    await fetchCart()
  }

  async function removeFromCart(id) {
    await removeFromCartApi(id)
    await fetchCart()
  }

  async function clearCart() {
    await clearCartApi()
    items.value = []
  }

  function $reset() {
    items.value = []
  }

  return {
    items,
    count,
    fetchCart,
    addToCart,
    removeFromCart,
    clearCart,
    $reset
  }
})
