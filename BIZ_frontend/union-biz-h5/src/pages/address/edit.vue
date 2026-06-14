<template>
  <view class="edit-page">
    <view class="form-section">
      <view class="form-item">
        <text class="form-label">收货人</text>
        <input class="form-input" v-model="form.realName" placeholder="请输入收货人姓名" />
      </view>
      <view class="form-item">
        <text class="form-label">手机号</text>
        <input class="form-input" v-model="form.phone" placeholder="请输入手机号" type="number" maxlength="11" />
      </view>
      <view class="form-item">
        <text class="form-label">所在地区</text>
        <picker mode="multiSelector" :range="regionColumns" :value="regionIndex"
          @columnchange="onColumnChange" @change="onRegionConfirm">
          <view class="picker-row">
            <text class="form-input" :class="{ placeholder: !regionText }">{{ regionText || '请选择省/市/区' }}</text>
            <uni-icons type="right" size="16" color="#ccc"></uni-icons>
          </view>
        </picker>
      </view>
      <view class="form-item">
        <text class="form-label">详细地址</text>
        <input class="form-input" v-model="form.detail" placeholder="楼号、门牌号等" />
      </view>
      <view class="form-item switch-item">
        <text class="form-label">设为默认</text>
        <switch :checked="form.isDefault === 1" @change="form.isDefault = $event.detail.value ? 1 : 0" color="#ff6b35" />
      </view>
    </view>
    <view class="save-btn" @click="saveAddress">保存</view>
  </view>
</template>

<script setup>
import { ref, computed, reactive } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getAddressDetail, addAddress, updateAddress } from '@/api/address'
import { regionData } from '@/static/region-data'

const addressId = ref(null)
const form = ref({ realName: '', phone: '', province: '', city: '', district: '', detail: '', isDefault: 0 })

// 三级联动索引
const regionIndex = reactive([0, 0, 0])

// 计算当前列数据
const regionColumns = computed(() => {
  const provinces = regionData.provinces
  const provinceName = provinces[regionIndex[0]]
  const cityList = regionData.citys[provinceName] || []
  const cityName = cityList[regionIndex[1]] || ''
  const districtList = regionData.districts[cityName] || regionData.districts[cityList[0]] || []
  return [provinces, cityList, districtList]
})

const regionText = computed(() => {
  const { province, city, district } = form.value
  return province ? `${province} ${city} ${district}` : ''
})

// 列变化时更新索引
const onColumnChange = (e) => {
  const { column, value } = e.detail
  if (column === 0) {
    regionIndex[0] = value
    regionIndex[1] = 0
    regionIndex[2] = 0
  } else if (column === 1) {
    regionIndex[1] = value
    regionIndex[2] = 0
  } else {
    regionIndex[2] = value
  }
}

// 确认选择
const onRegionConfirm = () => {
  const cols = regionColumns.value
  form.value.province = cols[0][regionIndex[0]] || ''
  form.value.city = cols[1][regionIndex[1]] || ''
  form.value.district = cols[2][regionIndex[2]] || ''
}

const saveAddress = async () => {
  if (!form.value.realName) { uni.showToast({ title: '请输入收货人', icon: 'none' }); return }
  if (!form.value.phone || form.value.phone.length !== 11) { uni.showToast({ title: '请输入正确手机号', icon: 'none' }); return }
  if (!form.value.province) { uni.showToast({ title: '请选择地区', icon: 'none' }); return }
  if (!form.value.detail) { uni.showToast({ title: '请输入详细地址', icon: 'none' }); return }
  try {
    if (addressId.value) {
      await updateAddress({ ...form.value, id: addressId.value })
    } else {
      await addAddress(form.value)
    }
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 1500)
  } catch (e) {}
}

onLoad(async (options) => {
  if (options.id) {
    addressId.value = options.id
    try {
      const res = await getAddressDetail(options.id)
      if (res.code === 200) {
        form.value = res.data
        // 回显地区索引
        const pi = regionData.provinces.indexOf(res.data.province)
        if (pi >= 0) {
          regionIndex[0] = pi
          const cityList = regionData.citys[res.data.province] || []
          const ci = cityList.indexOf(res.data.city)
          if (ci >= 0) {
            regionIndex[1] = ci
            const districtList = regionData.districts[res.data.city] || []
            const di = districtList.indexOf(res.data.district)
            if (di >= 0) regionIndex[2] = di
          }
        }
      }
    } catch (e) {}
  }
})
</script>

<style scoped>
.edit-page { background: #f5f5f5; min-height: 100vh; padding: 20rpx; }
.form-section { background: #fff; border-radius: 16rpx; padding: 8rpx 24rpx; }
.form-item { display: flex; align-items: center; padding: 24rpx 0; border-bottom: 1rpx solid #f5f5f5; }
.form-item:last-child { border-bottom: none; }
.form-label { width: 160rpx; font-size: 28rpx; color: #333; flex-shrink: 0; }
.form-input { flex: 1; font-size: 28rpx; color: #333; }
.placeholder { color: #ccc; }
.picker-row { display: flex; align-items: center; flex: 1; }
.switch-item { justify-content: space-between; }
.save-btn { background: #ff6b35; color: #fff; text-align: center; padding: 28rpx; border-radius: 44rpx; font-size: 30rpx; margin-top: 60rpx; }
</style>