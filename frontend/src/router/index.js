import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import MainLayout from '../layouts/MainLayout.vue'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录', guestOnly: true }
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('../views/Register.vue'),
    meta: { title: '注册', guestOnly: true }
  },
  {
    path: '/',
    component: MainLayout,
    children: [
      {
        path: '',
        name: 'home',
        component: () => import('../views/Home.vue'),
        meta: { title: '首页', activeMenu: '/' }
      },
      {
        path: 'items/:id',
        name: 'item-detail',
        component: () => import('../views/ItemDetail.vue'),
        meta: { title: '物品详情', activeMenu: '/' }
      },
      {
        path: 'publish',
        name: 'publish',
        component: () => import('../views/Publish.vue'),
        meta: { title: '发布信息', requiresAuth: true, activeMenu: '/publish' }
      },
      {
        path: 'publish/:id',
        name: 'item-edit',
        component: () => import('../views/Publish.vue'),
        meta: { title: '编辑信息', requiresAuth: true, activeMenu: '/my-items' }
      },
      {
        path: 'my-items',
        name: 'my-items',
        component: () => import('../views/MyItems.vue'),
        meta: { title: '我的发布', requiresAuth: true, activeMenu: '/my-items' }
      },
      {
        path: 'my-claims',
        name: 'my-claims',
        component: () => import('../views/MyClaims.vue'),
        meta: { title: '我的认领', requiresAuth: true, activeMenu: '/my-claims' }
      },
      {
        path: 'profile',
        name: 'profile',
        component: () => import('../views/Profile.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      { path: '', redirect: '/admin/items' },
      {
        path: 'items',
        name: 'admin-items',
        component: () => import('../views/AdminItems.vue'),
        meta: { title: '信息管理', requiresAuth: true, requiresAdmin: true, activeMenu: '/admin/items' }
      },
      {
        path: 'categories',
        name: 'admin-categories',
        component: () => import('../views/AdminCategories.vue'),
        meta: { title: '分类管理', requiresAuth: true, requiresAdmin: true, activeMenu: '/admin/categories' }
      },
      {
        path: 'claims',
        name: 'admin-claims',
        component: () => import('../views/AdminClaims.vue'),
        meta: { title: '认领管理', requiresAuth: true, requiresAdmin: true, activeMenu: '/admin/claims' }
      },
      {
        path: 'returns',
        name: 'admin-returns',
        component: () => import('../views/AdminReturns.vue'),
        meta: { title: '归还流水', requiresAuth: true, requiresAdmin: true, activeMenu: '/admin/returns' }
      },
      {
        path: 'stats',
        name: 'admin-stats',
        component: () => import('../views/AdminStats.vue'),
        meta: { title: '数据统计', requiresAuth: true, requiresAdmin: true, activeMenu: '/admin/stats' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('../views/NotFound.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach(async (to) => {
  document.title = to.meta.title ? `${to.meta.title} - 校园失物招领平台` : '校园失物招领平台'
  const userStore = useUserStore()
  if (userStore.token && !userStore.loaded) {
    await userStore.fetchMe()
  }
  if (to.meta.requiresAuth && !userStore.isLogin) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.matched.some((r) => r.meta.requiresAdmin) && !userStore.isAdmin) {
    ElMessage.warning('无权限访问管理后台')
    return { name: 'home' }
  }
  if (to.meta.guestOnly && userStore.isLogin) {
    return { name: 'home' }
  }
  return true
})

export default router
