<template>
  <header class="navbar">
    <div class="navbar-inner">
      <!-- Left: Logo -->
      <router-link to="/" class="logo">
        <img src="/favicon.png" alt="logo" class="logo-img" />
        <span class="logo-text">校园二手书</span>
      </router-link>

      <!-- Center: Search -->
      <div class="search-box">
        <el-input
          v-model="keyword"
          placeholder="搜索书籍..."
          :prefix-icon="Search"
          clearable
          @keyup.enter="doSearch"
          class="search-input"
        />
        <el-button type="primary" @click="doSearch" :icon="Search">搜索</el-button>
      </div>

      <!-- Right: Actions -->
      <div class="nav-actions">
        <template v-if="!userStore.isLoggedIn">
          <el-button type="primary" @click="router.push('/login')">登录 / 注册</el-button>
        </template>
        <template v-else-if="!userStore.isAdmin">
          <el-button type="primary" @click="router.push('/publish')" :icon="Plus">发布</el-button>
          <el-badge :value="cartStore.count" :hidden="!cartStore.count" class="nav-badge">
            <el-button circle :icon="ShoppingCart" @click="router.push('/profile/cart')" />
          </el-badge>
          <el-badge :value="messageStore.unreadCount" :hidden="!messageStore.unreadCount" class="nav-badge">
            <el-button circle :icon="Bell" @click="router.push('/profile/messages')" />
          </el-badge>
          <el-dropdown trigger="click">
            <span class="user-info">
              <el-avatar :size="32" :icon="User" />
              <span class="nickname">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/profile/info')">个人中心</el-dropdown-item>
                <el-dropdown-item @click="router.push('/profile/orders')">我的订单</el-dropdown-item>
                <el-dropdown-item @click="router.push('/profile/my-listings')">我的发布</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button type="warning" @click="router.push('/admin/dashboard')">管理后台</el-button>
          <el-dropdown trigger="click">
            <span class="user-info">
              <el-avatar :size="32" :icon="User" />
              <span class="nickname">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </div>
    </div>
  </header>
  <!-- Spacer so content doesn't hide behind fixed navbar -->
  <div class="navbar-spacer"></div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Search, Plus, ShoppingCart, Bell, User } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { useMessageStore } from '@/stores/message'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const cartStore = useCartStore()
const messageStore = useMessageStore()

const keyword = ref(route.query.keyword || '')

function doSearch() {
  const trimmed = keyword.value.trim()
  if (trimmed) {
    router.push({ path: '/', query: { keyword: trimmed } })
  } else {
    router.push({ path: '/' })
  }
}

function handleLogout() {
  userStore.logout()
  cartStore.$reset()
  messageStore.$reset()
  ElMessage.success('已退出登录')
}

onMounted(() => {
  if (userStore.isLoggedIn && !userStore.isAdmin) {
    cartStore.fetchCart()
    messageStore.fetchUnreadCount()
  }
})
</script>

<style scoped>
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: var(--navbar-height);
  background: var(--color-bg-white);
  box-shadow: var(--shadow-light);
  z-index: 1000;
  display: flex;
  align-items: center;
}

.navbar-inner {
  max-width: var(--content-max-width);
  width: 100%;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.navbar-spacer {
  height: var(--navbar-height);
}

/* Logo */
.logo {
  display: flex;
  align-items: center;
  gap: 6px;
  text-decoration: none;
  color: var(--color-text-primary);
  flex-shrink: 0;
}
.logo-img {
  width: 32px;
  height: 32px;
  object-fit: contain;
}
.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: var(--color-primary);
}

/* Search */
.search-box {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  max-width: 520px;
}
.search-input {
  flex: 1;
}
.search-input :deep(.el-input__wrapper) {
  border-radius: 20px;
}

/* Actions */
.nav-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.nav-badge {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: var(--radius-base);
  transition: background 0.2s;
}
.user-info:hover {
  background: var(--color-bg);
}
.nickname {
  font-size: 14px;
  color: var(--color-text-regular);
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* Responsive */
@media (max-width: 768px) {
  .navbar-inner {
    padding: 0 12px;
    gap: 8px;
  }
  .search-box {
    max-width: 200px;
  }
  .logo-text {
    display: none;
  }
  .nickname {
    display: none;
  }
}
</style>
