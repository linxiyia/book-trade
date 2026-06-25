<template>
  <div class="profile-layout">
    <div class="container">
      <div class="profile-wrapper">
        <!-- Left Sidebar -->
        <aside class="profile-sidebar">
          <div class="sidebar-card">
            <div class="sidebar-header">
              <el-avatar :size="56" :icon="UserFilled" />
              <div class="sidebar-user-info">
                <div class="sidebar-nickname">{{ userStore.userInfo?.nickname || userStore.userInfo?.username || '用户' }}</div>
                <div class="sidebar-username">@{{ userStore.userInfo?.username }}</div>
              </div>
            </div>
            <el-menu
              :default-active="activeMenu"
              router
              class="sidebar-menu"
              @select="handleMenuSelect"
            >
              <el-menu-item index="/profile/info">
                <el-icon><User /></el-icon>
                <span>个人信息</span>
              </el-menu-item>

              <el-menu-item index="/profile/my-listings">
                <el-icon><Collection /></el-icon>
                <span>我的发布</span>
              </el-menu-item>
              <el-menu-item index="/profile/cart">
                <el-icon><ShoppingCart /></el-icon>
                <span>购物车</span>
                <el-badge :value="cartStore.count" :hidden="!cartStore.count" class="sidebar-badge" />
              </el-menu-item>
              <el-menu-item index="/profile/orders">
                <el-icon><Document /></el-icon>
                <span>我的订单</span>
              </el-menu-item>
              <el-menu-item index="/profile/messages">
                <el-icon><Bell /></el-icon>
                <span>消息通知</span>
                <el-badge :value="messageStore.unreadCount" :hidden="!messageStore.unreadCount" class="sidebar-badge" />
              </el-menu-item>
              <el-menu-item index="/profile/chat">
                <el-icon><ChatDotRound /></el-icon>
                <span>消息聊天</span>
              </el-menu-item>
              <el-menu-item index="/profile/stats">
                <el-icon><DataAnalysis /></el-icon>
                <span>数据统计</span>
              </el-menu-item>
            </el-menu>
          </div>
        </aside>

        <!-- Right Content -->
        <main class="profile-content">
          <router-view />
        </main>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { User, UserFilled, Collection, ShoppingCart, Document, Bell, ChatDotRound, DataAnalysis } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { useMessageStore } from '@/stores/message'

const route = useRoute()
const userStore = useUserStore()
const cartStore = useCartStore()
const messageStore = useMessageStore()

const activeMenu = computed(() => route.path)

function handleMenuSelect(index) {
  // menu navigation handled by router prop
}

onMounted(() => {
  if (userStore.isLoggedIn && !userStore.isAdmin) {
    cartStore.fetchCart()
    messageStore.fetchUnreadCount()
  }
})
</script>

<style scoped>
.profile-layout {
  padding: 20px 0 40px;
  min-height: calc(100vh - var(--navbar-height) - 40px);
}

.profile-wrapper {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

/* Sidebar */
.profile-sidebar {
  flex-shrink: 0;
  width: 240px;
}

.sidebar-card {
  background: var(--color-bg-white);
  border-radius: var(--radius-base);
  box-shadow: var(--shadow-base);
  overflow: hidden;
  position: sticky;
  top: calc(var(--navbar-height) + 20px);
}

.sidebar-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 24px 20px 20px;
  border-bottom: 1px solid var(--color-border-light);
}

.sidebar-user-info {
  flex: 1;
  min-width: 0;
}

.sidebar-nickname {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sidebar-username {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-top: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sidebar-menu {
  border-right: none;
}

.sidebar-menu .el-menu-item {
  font-size: 14px;
  height: 48px;
  line-height: 48px;
}

.sidebar-menu .el-menu-item.is-active {
  background-color: var(--color-primary-lighter);
  color: var(--color-primary);
  font-weight: 500;
}

.sidebar-badge {
  margin-left: auto;
}

/* Content */
.profile-content {
  flex: 1;
  min-width: 0;
  min-height: 500px;
}

/* Responsive */
@media (max-width: 768px) {
  .profile-wrapper {
    flex-direction: column;
  }

  .profile-sidebar {
    width: 100%;
  }

  .sidebar-card {
    position: static;
  }

  .sidebar-header {
    padding: 16px;
  }

  .sidebar-menu {
    display: flex;
    overflow-x: auto;
  }

  .sidebar-menu .el-menu-item {
    flex-shrink: 0;
    padding: 0 12px;
    font-size: 13px;
  }
}
</style>
