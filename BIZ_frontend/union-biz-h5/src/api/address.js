import request from '@/utils/request'

/**
 * 收货地址列表
 */
export function getAddressList() {
  return request({
    url: '/address/list',
    method: 'GET'
  })
}

/**
 * 收货地址详情
 * @param {number} id 地址ID
 */
export function getAddressDetail(id) {
  return request({
    url: `/address/${id}`,
    method: 'GET'
  })
}

/**
 * 新增收货地址
 * @param {object} data { realName, phone, province, city, district, detail, isDefault }
 */
export function addAddress(data) {
  return request({
    url: '/address/add',
    method: 'POST',
    data
  })
}

/**
 * 编辑收货地址
 * @param {object} data { id, realName, phone, province, city, district, detail, isDefault }
 */
export function updateAddress(data) {
  return request({
    url: '/address/update',
    method: 'PUT',
    data
  })
}

/**
 * 删除收货地址
 * @param {number} id 地址ID
 */
export function deleteAddress(id) {
  return request({
    url: `/address/${id}`,
    method: 'DELETE'
  })
}

/**
 * 设为默认地址
 * @param {number} id 地址ID
 */
export function setDefaultAddress(id) {
  return request({
    url: `/address/${id}/default`,
    method: 'PUT'
  })
}