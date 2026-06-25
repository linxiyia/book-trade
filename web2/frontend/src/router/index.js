import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/auth'
import { useUserStore } from '@/stores/user'

const routes = [
  // ========== PUBLIC ==========
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', guest: true }
  },
  {
    path: '/books/:id',
    name: 'BookDetail',
    component: () => import('@/views/BookDetail.vue'),
    meta: { title: '书籍详情' }
  },

  // ========== USER ==========
  {
    path: '/publish',
    name: 'PublishBook',
    component: () => import('@/views/PublishBook.vue'),
    meta: { title: '发布书籍', auth: true }
  },
  {
    path: '/publish/:id',
    name: 'EditBook',
    component: () => import('@/views/PublishBook.vue'),
    meta: { title: '编辑书籍', auth: true }
  },
  {
    path: '/profile',
    component: () => import('@/views/profile/ProfileLayout.vue'),
    meta: { title: '个人中心', auth: true },
    redirect: '/profile/info',
    children: [
      {
        path: 'info',
        name: 'ProfileInfo',
        component: () => import('@/views/profile/UserInfo.vue'),
        meta: { title: '个人信息' }
      },

      {
        path: 'my-listings',
        name: 'MyBooks',
        component: () => import('@/views/profile/MyBooks.vue'),
        meta: { title: '我的发布' }
      },
      {
        path: 'cart',
        name: 'Cart',
        component: () => import('@/views/profile/Cart.vue'),
        meta: { title: '购物车' }
      },
      {
        path: 'orders',
        name: 'Orders',
        component: () => import('@/views/profile/Orders.vue'),
        meta: { title: '我的订单' }
      },
      {
        path: 'messages',
        name: 'Messages',
        component: () => import('@/views/profile/Messages.vue'),
        meta: { title: '消息通知' }
      },
      {
        path: 'stats',
        name: 'UserStats',
        component: () => import('@/views/profile/UserStats.vue'),
        meta: { title: '数据统计' }
      },
      {
        path: 'chat',
        name: 'Chat',
        component: () => import('@/views/profile/Chat.vue'),
        meta: { title: '消息聊天' }
      }
    ]
  },

  // ========== ADMIN ==========
  {
    path: '/admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { title: '管理后台', auth: true, role: 'admin' },
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '概览' }
      },
      {
        path: 'books',
        name: 'AdminBooks',
        component: () => import('@/views/admin/Books.vue'),
        meta: { title: '书籍管理' }
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        component: () => import('@/views/admin/Orders.vue'),
        meta: { title: '订单管理' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/Users.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'stats',
        name: 'AdminStats',
        component: () => import('@/views/admin/Stats.vue'),
        meta: { title: '平台统计' }
      }
    ]
  },

  // ========== 404 ==========
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '404' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

// Navigation guards
router.beforeEach(async (to, from, next) => {
  // Set page title
  document.title = (to.meta.title ? to.meta.title + ' - ' : '') + '校园二手书交易平台'

  const token = getToken()

  // Guest guard: redirect logged-in users away from login page
  if (to.meta.guest && token) {
    next('/')
    return
  }

  // Auth guard: require login
  if (to.meta.auth && !token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }

  // Role guard: require admin
  if (to.meta.role === 'admin') {
    const userStore = useUserStore()
    // If user info not loaded yet, fetch it
    if (!userStore.userInfo && token) {
      try {
        await userStore.fetchUserInfo()
      } catch {
        userStore.logout()
        next('/login')
        return
      }
    }
    if (!userStore.isAdmin) {
      next('/')
      return
    }
  }

  next()
})

export default router
