import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/views/layout/Layout.vue'),
    redirect: '/dashboard',
    children: [
      // 控制台
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Dashboard.vue'),
        meta: { title: '控制台' }
      },
      // 商品管理
      {
        path: 'product/list',
        name: 'ProductList',
        component: () => import('@/views/product/ProductList.vue'),
        meta: { title: '商品列表' }
      },
      {
        path: 'product/add',
        name: 'ProductAdd',
        component: () => import('@/views/product/ProductEdit.vue'),
        meta: { title: '新增商品' }
      },
      {
        path: 'product/edit/:id',
        name: 'ProductEdit',
        component: () => import('@/views/product/ProductEdit.vue'),
        meta: { title: '编辑商品' }
      },
      {
        path: 'product/category',
        name: 'ProductCategory',
        component: () => import('@/views/product/Category.vue'),
        meta: { title: '商品分类' }
      },
      {
        path: 'product/brand',
        name: 'ProductBrand',
        component: () => import('@/views/product/BrandList.vue'),
        meta: { title: '品牌管理' }
      },
      {
        path: 'product/comment',
        name: 'ProductComment',
        component: () => import('@/views/product/CommentList.vue'),
        meta: { title: '评论管理' }
      },
      {
        path: 'product/guarantee',
        name: 'ProductGuarantee',
        component: () => import('@/views/product/GuaranteeList.vue'),
        meta: { title: '保障服务' }
      },
      // 订单管理
      {
        path: 'order/list',
        name: 'OrderList',
        component: () => import('@/views/order/OrderList.vue'),
        meta: { title: '订单列表' }
      },
      // 用户管理
      {
        path: 'user/list',
        name: 'UserList',
        component: () => import('@/views/user/UserList.vue'),
        meta: { title: '用户列表' }
      },
      {
        path: 'user/group',
        name: 'UserGroup',
        component: () => import('@/views/user/UserGroup.vue'),
        meta: { title: '用户分组' }
      },
      {
        path: 'user/tag',
        name: 'UserTag',
        component: () => import('@/views/user/UserTag.vue'),
        meta: { title: '用户标签' }
      },
      {
        path: 'user/level',
        name: 'UserLevel',
        component: () => import('@/views/user/UserLevel.vue'),
        meta: { title: '用户等级' }
      },
      // 营销管理
      {
        path: 'marketing/seckill',
        name: 'SeckillList',
        component: () => import('@/views/marketing/SeckillList.vue'),
        meta: { title: '秒杀管理' }
      },
      {
        path: 'marketing/bargain',
        name: 'BargainList',
        component: () => import('@/views/marketing/BargainList.vue'),
        meta: { title: '砍价管理' }
      },
      {
        path: 'marketing/combination',
        name: 'CombinationList',
        component: () => import('@/views/marketing/CombinationList.vue'),
        meta: { title: '拼团管理' }
      },
      {
        path: 'marketing/coupon',
        name: 'CouponList',
        component: () => import('@/views/marketing/CouponList.vue'),
        meta: { title: '优惠券管理' }
      },
      // 内容管理
      {
        path: 'content/article',
        name: 'ArticleList',
        component: () => import('@/views/content/ArticleList.vue'),
        meta: { title: '文章管理' }
      },
      {
        path: 'content/category',
        name: 'ArticleCategory',
        component: () => import('@/views/content/ArticleCategory.vue'),
        meta: { title: '文章分类' }
      },
      // 财务管理
      {
        path: 'finance/withdraw',
        name: 'WithdrawList',
        component: () => import('@/views/finance/WithdrawList.vue'),
        meta: { title: '提现审核' }
      },
      {
        path: 'finance/log',
        name: 'FinanceLog',
        component: () => import('@/views/finance/FinanceLog.vue'),
        meta: { title: '资金记录' }
      },
      // 系统设置
      {
        path: 'system/role',
        name: 'RoleList',
        component: () => import('@/views/system/RoleList.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'system/admin',
        name: 'AdminList',
        component: () => import('@/views/system/AdminList.vue'),
        meta: { title: '管理员管理' }
      },
      {
        path: 'system/menu',
        name: 'MenuList',
        component: () => import('@/views/system/MenuList.vue'),
        meta: { title: '菜单管理' }
      },
      {
        path: 'system/config',
        name: 'SystemConfig',
        component: () => import('@/views/system/SystemConfig.vue'),
        meta: { title: '商城配置' }
      },
      {
        path: 'system/notification',
        name: 'NotificationConfig',
        component: () => import('@/views/system/NotificationConfig.vue'),
        meta: { title: '通知配置' }
      },
      {
        path: 'system/freight',
        name: 'FreightTemplate',
        component: () => import('@/views/system/FreightTemplate.vue'),
        meta: { title: '运费模板' }
      },
      {
        path: 'system/pickup',
        name: 'PickupPoint',
        component: () => import('@/views/system/PickupPoint.vue'),
        meta: { title: '提货点管理' }
      },
      {
        path: 'system/verifier',
        name: 'VerifierList',
        component: () => import('@/views/system/VerifierList.vue'),
        meta: { title: '核销员管理' }
      },
      // 装修管理
      {
        path: 'decoration/template',
        name: 'PageTemplate',
        component: () => import('@/views/decoration/PageTemplate.vue'),
        meta: { title: '页面模板' }
      },
      {
        path: 'decoration/material',
        name: 'MaterialList',
        component: () => import('@/views/decoration/MaterialList.vue'),
        meta: { title: '素材管理' }
      },
      {
        path: 'decoration/theme',
        name: 'ThemeConfig',
        component: () => import('@/views/decoration/ThemeConfig.vue'),
        meta: { title: '一键换色' }
      },
      // 维护管理
      {
        path: 'maintenance/express',
        name: 'ExpressCompany',
        component: () => import('@/views/maintenance/ExpressCompany.vue'),
        meta: { title: '物流公司' }
      },
      {
        path: 'maintenance/log',
        name: 'OperLog',
        component: () => import('@/views/maintenance/OperLog.vue'),
        meta: { title: '操作日志' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    return true
  } else if (!token) {
    return '/login'
  } else {
    return true
  }
})

export default router