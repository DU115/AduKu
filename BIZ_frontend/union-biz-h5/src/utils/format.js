/**
 * 日期格式化
 */
export function formatDate(date, fmt = 'YYYY-MM-DD HH:mm:ss') {
  if (!date) return ''
  const d = new Date(date)
  if (isNaN(d.getTime())) return ''
  const map = {
    'YYYY': d.getFullYear(),
    'MM': String(d.getMonth() + 1).padStart(2, '0'),
    'DD': String(d.getDate()).padStart(2, '0'),
    'HH': String(d.getHours()).padStart(2, '0'),
    'mm': String(d.getMinutes()).padStart(2, '0'),
    'ss': String(d.getSeconds()).padStart(2, '0')
  }
  let result = fmt
  for (const [k, v] of Object.entries(map)) {
    result = result.replace(k, v)
  }
  return result
}

/**
 * 金额格式化
 */
export function formatMoney(amount, prefix = '¥') {
  if (amount === null || amount === undefined || amount === '') return `${prefix}0.00`
  const num = Number(amount)
  if (isNaN(num)) return `${prefix}0.00`
  return `${prefix}${num.toFixed(2)}`
}

/**
 * 手机号脱敏
 */
export function formatPhone(phone) {
  if (!phone || phone.length < 7) return phone || ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

/**
 * 订单状态文本
 */
export const ORDER_STATUS_TEXT = {
  0: '待付款',
  1: '待发货',
  2: '待收货',
  3: '待评价',
  4: '已完成',
  5: '已取消',
  6: '退款中',
  7: '已退款'
}

/**
 * 订单状态颜色
 */
export const ORDER_STATUS_COLOR = {
  0: '#ff6b35',
  1: '#409EFF',
  2: '#E6A23C',
  3: '#67C23A',
  4: '#67C23A',
  5: '#909399',
  6: '#F56C6C',
  7: '#F56C6C'
}
