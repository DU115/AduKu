/**
 * 通用状态
 */
export const STATUS_OPTIONS = [
  { value: 1, label: '启用', type: 'success' },
  { value: 0, label: '禁用', type: 'danger' }
]

/**
 * 订单状态
 */
export const ORDER_STATUS = [
  { value: 0, label: '待付款', type: 'warning' },
  { value: 1, label: '待发货', type: 'primary' },
  { value: 2, label: '待收货', type: '' },
  { value: 3, label: '待评价', type: 'success' },
  { value: 4, label: '已完成', type: 'success' },
  { value: 5, label: '已取消', type: 'info' },
  { value: 6, label: '退款中', type: 'danger' },
  { value: 7, label: '已退款', type: 'danger' }
]

/**
 * 支付方式
 */
export const PAY_TYPE = [
  { value: 'wechat', label: '微信支付', type: 'success' },
  { value: 'alipay', label: '支付宝', type: 'primary' },
  { value: 'balance', label: '余额支付', type: 'warning' }
]

/**
 * 用户状态
 */
export const USER_STATUS = [
  { value: 1, label: '正常', type: 'success' },
  { value: 0, label: '禁用', type: 'danger' }
]

/**
 * 商品状态
 */
export const PRODUCT_STATUS = [
  { value: 1, label: '上架', type: 'success' },
  { value: 0, label: '下架', type: 'info' }
]

/**
 * 退款状态
 */
export const REFUND_STATUS = [
  { value: 0, label: '待审核', type: 'warning' },
  { value: 1, label: '已同意', type: 'success' },
  { value: 2, label: '已拒绝', type: 'danger' }
]

/**
 * 提现状态
 */
export const WITHDRAW_STATUS = [
  { value: 0, label: '待审核', type: 'warning' },
  { value: 1, label: '已通过', type: 'success' },
  { value: 2, label: '已拒绝', type: 'danger' }
]

/**
 * 优惠券类型
 */
export const COUPON_TYPE = [
  { value: 1, label: '满减券', type: 'primary' },
  { value: 2, label: '折扣券', type: 'success' },
  { value: 3, label: '立减券', type: 'warning' }
]

/**
 * 活动状态
 */
export const ACTIVITY_STATUS = [
  { value: 0, label: '未开始', type: 'info' },
  { value: 1, label: '进行中', type: 'success' },
  { value: 2, label: '已结束', type: 'danger' }
]

/**
 * 菜单类型
 */
export const MENU_TYPE = [
  { value: 0, label: '目录', type: 'primary' },
  { value: 1, label: '菜单', type: 'success' },
  { value: 2, label: '按钮', type: 'warning' }
]

/**
 * 资金流水类型
 */
export const BALANCE_TYPE = [
  { value: 'recharge', label: '充值', type: 'success' },
  { value: 'consume', label: '消费', type: 'primary' },
  { value: 'refund', label: '退款', type: 'warning' },
  { value: 'commission', label: '佣金', type: 'success' },
  { value: 'withdraw', label: '提现', type: 'danger' }
]
