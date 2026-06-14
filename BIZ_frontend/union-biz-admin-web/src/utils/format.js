/**
 * 日期格式化
 * @param {string|number|Date} date
 * @param {string} fmt 格式模板 默认 'YYYY-MM-DD HH:mm:ss'
 */
export function formatDate(date, fmt = 'YYYY-MM-DD HH:mm:ss') {
  if (!date) return '-'
  const d = new Date(date)
  if (isNaN(d.getTime())) return '-'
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
 * @param {number|string} amount
 * @param {string} prefix 前缀 默认 '¥'
 */
export function formatMoney(amount, prefix = '¥') {
  if (amount === null || amount === undefined || amount === '') return `${prefix}0.00`
  const num = Number(amount)
  if (isNaN(num)) return `${prefix}0.00`
  return `${prefix}${num.toFixed(2)}`
}

/**
 * 手机号脱敏
 * @param {string} phone
 */
export function formatPhone(phone) {
  if (!phone || phone.length < 7) return phone || ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

/**
 * 百分比格式化
 * @param {number} value 0-100 的值
 * @param {boolean} showSign 是否显示 +/- 号
 */
export function formatPercent(value, showSign = false) {
  if (value === null || value === undefined) return '0%'
  const num = Number(value)
  if (isNaN(num)) return '0%'
  const prefix = showSign && num > 0 ? '+' : ''
  return `${prefix}${num.toFixed(2)}%`
}

/**
 * 数字格式化（千分位）
 * @param {number|string} num
 */
export function formatNumber(num) {
  if (num === null || num === undefined) return '0'
  return Number(num).toLocaleString('zh-CN')
}

/**
 * 状态映射工具
 * @param {Array} list [{ value, label, type }]
 * @param {*} value
 * @param {string} fallback
 */
export function statusMap(list, value, fallback = '-') {
  const item = list.find(i => i.value === value || i.value === Number(value))
  return item ? item.label : fallback
}

/**
 * 获取状态对应的 tag 类型
 * @param {Array} list [{ value, label, type }]
 * @param {*} value
 */
export function statusType(list, value) {
  const item = list.find(i => i.value === value || i.value === Number(value))
  return item?.type || 'info'
}
