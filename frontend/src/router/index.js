import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/Home.vue')
      },
      {
        path: 'articles',
        name: 'Articles',
        component: () => import('@/views/Articles.vue')
      },
      {
        path: 'articles/:id',
        name: 'ArticleDetail',
        component: () => import('@/views/ArticleDetail.vue')
      },
      {
        path: 'projects',
        name: 'Projects',
        component: () => import('@/views/Projects.vue')
      },
      {
        path: 'projects/:id',
        name: 'ProjectDetail',
        component: () => import('@/views/ProjectDetail.vue')
      },
      {
        path: 'docs',
        name: 'Docs',
        component: () => import('@/views/Docs.vue')
      },
      {
        path: 'docs/:id',
        name: 'DocDetail',
        component: () => import('@/views/DocDetail.vue')
      },
      {
        path: 'navigation',
        name: 'Navigation',
        component: () => import('@/views/Navigation.vue')
      },
      {
        path: 'about',
        name: 'About',
        component: () => import('@/views/About.vue')
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        redirect: '/admin/dashboard'
      },
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue')
      },
      {
        path: 'articles',
        name: 'AdminArticles',
        component: () => import('@/views/admin/Articles.vue')
      },
      {
        path: 'articles/edit/:id?',
        name: 'AdminArticleEdit',
        component: () => import('@/views/admin/ArticleEdit.vue')
      },
      {
        path: 'projects',
        name: 'AdminProjects',
        component: () => import('@/views/admin/Projects.vue')
      },
      {
        path: 'projects/edit/:id?',
        name: 'AdminProjectEdit',
        component: () => import('@/views/admin/ProjectEdit.vue')
      },
      {
        path: 'home',
        name: 'AdminHome',
        component: () => import('@/views/admin/Home.vue')
      },
      {
        path: 'documents',
        name: 'AdminDocuments',
        component: () => import('@/views/admin/Documents.vue')
      },
      {
        path: 'documents/edit/:id?',
        name: 'AdminDocumentEdit',
        component: () => import('@/views/admin/DocumentEdit.vue')
      },
      {
        path: 'navigations',
        name: 'AdminNavigations',
        component: () => import('@/views/admin/Navigations.vue')
      },
      {
        path: 'about',
        name: 'AdminAbout',
        component: () => import('@/views/admin/About.vue')
      },
      {
        path: 'settings',
        name: 'AdminSettings',
        component: () => import('@/views/admin/Settings.vue')
      },
      {
        path: 'files',
        name: 'AdminFiles',
        component: () => import('@/views/admin/FileManager.vue')
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  console.log('路由守卫:', {
    to: to.path,
    isLoggedIn: userStore.isLoggedIn,
    user: userStore.user,
    requiresAuth: to.meta.requiresAuth,
    requiresAdmin: to.meta.requiresAdmin
  })
  
  // 如果需要认证但未登录，跳转到登录页
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    console.log('需要登录，跳转到登录页')
    next('/login')
    return
  }
  
  // 如果需要管理员权限但用户不是管理员
  if (to.meta.requiresAdmin) {
    if (!userStore.user) {
      console.warn('需要管理员权限，但用户信息为空，跳转到登录页')
      next('/login')
      return
    }
    if (userStore.user.role !== 'ADMIN') {
      console.warn('需要管理员权限，当前用户角色:', userStore.user.role)
      next('/')
      return
    }
  }
  
  next()
})

export default router

