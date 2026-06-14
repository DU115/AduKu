import { defineStore } from 'pinia'
import { ref } from 'vue'

// 完整的静态菜单定义（后端菜单权限返回后可动态替换）
const allMenus = [
  { path: '/dashboard', title: '首页', icon: 'Odometer' },
  {
    title: '商品管理', icon: 'ShoppingBag', children: [
      { path: '/product/list', title: '商品列表' },
      { path: '/product/category', title: '商品分类' },
      { path: '/product/brand', title: '品牌管理' },
      { path: '/product/comment', title: '评论管理' },
      { path: '/product/guarantee', title: '保障服务' }
    ]
  },
  { path: '/order/list', title: '订单管理', icon: 'Document' },
  {
    title: '用户管理', icon: 'User', children: [
      { path: '/user/list', title: '用户列表' },
      { path: '/user/group', title: '用户分组' },
      { path: '/user/tag', title: '用户标签' },
      { path: '/user/level', title: '用户等级' }
    ]
  },
  {
    title: '营销管理', icon: 'Present', children: [
      { path: '/marketing/seckill', title: '秒杀活动' },
      { path: '/marketing/bargain', title: '砍价活动' },
      { path: '/marketing/combination', title: '拼团活动' },
      { path: '/marketing/coupon', title: '优惠券' }
    ]
  },
  {
    title: '内容管理', icon: 'Notebook', children: [
      { path: '/content/article', title: '文章管理' },
      { path: '/content/category', title: '文章分类' }
    ]
  },
  {
    title: '财务管理', icon: 'Money', children: [
      { path: '/finance/withdraw', title: '提现审核' },
      { path: '/finance/log', title: '资金明细' }
    ]
  },
  {
    title: '店铺装修', icon: 'Brush', children: [
      { path: '/decoration/template', title: '页面模板' },
      { path: '/decoration/material', title: '素材管理' },
      { path: '/decoration/theme', title: '主题配置' }
    ]
  },
  {
    title: '系统设置', icon: 'Setting', children: [
      { path: '/system/role', title: '角色管理' },
      { path: '/system/admin', title: '管理员' },
      { path: '/system/menu', title: '菜单管理' },
      { path: '/system/config', title: '系统配置' },
      { path: '/system/notification', title: '通知配置' },
      { path: '/system/freight', title: '运费模板' },
      { path: '/system/pickup', title: '自提点' },
      { path: '/system/verifier', title: '核销员' }
    ]
  },
  {
    title: '系统维护', icon: 'Tools', children: [
      { path: '/maintenance/express', title: '快递公司' },
      { path: '/maintenance/log', title: '操作日志' }
    ]
  }
]

export const usePermissionStore = defineStore('permission', () => {
  const menus = ref(allMenus)
  const buttons = ref([])

  function setMenus(list) {
    menus.value = list
  }

  function setButtons(list) {
    buttons.value = list
  }

  function hasPermission(code) {
    return buttons.value.includes(code)
  }

  // 可以后续扩展为从后端动态获取菜单
  async function fetchPermissions() {
    // const res = await getMenuList()
    // menus.value = res.data
  }

  return { menus, buttons, setMenus, setButtons, hasPermission, fetchPermissions }
})
