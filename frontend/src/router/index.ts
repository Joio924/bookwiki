import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import store from '@/store'
import { Tool } from '@/utils/tool'
import { message } from 'ant-design-vue'

// 注：vue-router 4.6.x 的 .mts 类型在项目 TS 配置下解析异常（meta 字段不被识别），
// 路由类型统一用 any，不影响运行时功能（meta/loginRequire / meta.adminRequire 运行时正常生效）
const routes: any[] = [
  {
    path: '/',
    name: 'home',
    component: HomeView
  },
  {
    path: '/about',
    name: 'about',
    // route level code-splitting
    // this generates a separate chunk (about.[hash].js) for this route
    // which is lazy-loaded when the route is visited.
    component: () => import(/* webpackChunkName: "about" */ '../views/AboutView.vue')
  },
  {
    path: '/favorite',
    name: 'Favorite',
    meta: { loginRequire: true } as any,
    component: () => import(/* webpackChunkName: "favorite" */ '../views/FavoriteView.vue')
  },
  {
    path: '/admin/ebook',
    name: 'AdminEbook',
    meta: { loginRequire: true, adminRequire: true } as any,
    component: () => import('../views/admin/admin-ebook.vue')
  },
  {
    path: '/admin/category',
    name: 'AdminCategory',
    meta: { loginRequire: true, adminRequire: true } as any,
    component: () => import('../views/admin/admin-category.vue')
  },
  {
    path: '/admin/doc',
    name: 'AdminDoc',
    meta: { loginRequire: true, adminRequire: true } as any,
    component: () => import( '../views/admin/admin-doc.vue')
  },
  {
    path: '/admin/user',
    name: 'AdminUser',
    meta: { loginRequire: true, adminRequire: true } as any,
    component: () => import( '../views/admin/admin-user.vue')
  },
  {
    path: '/doc',
    name: 'Doc',
    component: () => import( '../views/DocView.vue')
  }

]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

// 路由守卫：登录页校验 + 管理员页校验
router.beforeEach((to: any, from: any, next: any) => {
  // 需要登录才能进入的页面
  if (to.meta.loginRequire) {
    // 判断未登录
    if (Tool.isEmpty(store.state.user)) {
      message.warning("请先登录！");
      next('/');
      return;
    }
  }
  // 管理端页面只允许管理员进入（普通用户直接访问 URL 也会被挡回去）
  if (to.meta.adminRequire && store.state.user.role !== 'admin') {
    message.warning("没有权限：管理功能仅管理员可用");
    next('/');
    return;
  }
  next();
});

export default router
