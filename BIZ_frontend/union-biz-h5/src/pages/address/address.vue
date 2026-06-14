<template>
  <view class="address-page">
    <view class="address-list">
      <view class="address-item" v-for="item in addressList" :key="item.id" @click="handleSelect(item)">
        <view class="address-info">
          <view class="address-top">
            <text class="address-name">{{ item.realName }}</text>
            <text class="address-phone">{{ item.phone }}</text>
            <text v-if="item.isDefault === 1" class="default-tag">默认</text>
          </view>
          <text class="address-detail">{{ item.province }}{{ item.city }}{{ item.district }}{{ item.detail }}</text>
        </view>
        <view class="address-actions">
          <view class="action-item" @click.stop="setDefault(item)">
            <uni-icons :type="item.isDefault === 1 ? 'checkbox-filled' : 'circle'" size="18" :color="item.isDefault === 1 ? '#ff6b35' : '#ccc'"></uni-icons>
            <text>{{ item.isDefault === 1 ? '默认' : '设为默认' }}</text>
          </view>
          <view class="action-item" @click.stop="editAddress(item)">
            <uni-icons type="compose" size="18" color="#999"></uni-icons>
            <text>编辑</text>
          </view>
          <view class="action-item" @click.stop="delAddress(item)">
            <uni-icons type="trash" size="18" color="#999"></uni-icons>
            <text>删除</text>
          </view>
        </view>
      </view>
    </view>
    <view v-if="addressList.length === 0" class="empty-state">
      <text class="empty-text">暂无收货地址</text>
    </view>
    <view class="add-btn" @click="addNew">
      <text>新增收货地址</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { getAddressList, deleteAddress, setDefaultAddress } from '@/api/address'

const isSelect = ref(false)
const addressList = ref([])

const loadList = async () => {
  try {
    const res = await getAddressList()
    if (res.code === 200) addressList.value = res.data || []
  } catch (e) {}
}

const handleSelect = (item) => {
  if (isSelect.value) {
    const channel = getOpenerEventChannel()
    channel.emit('selectAddress', item)
    uni.navigateBack()
  }
}

const addNew = () => uni.navigateTo({ url: '/pages/address/edit' })
const editAddress = (item) => uni.navigateTo({ url: `/pages/address/edit?id=${item.id}` })

const setDefault = async (item) => {
  try {
    await setDefaultAddress(item.id)
    addressList.value.forEach(i => i.isDefault = i.id === item.id ? 1 : 0)
    uni.showToast({ title: '设置成功', icon: 'success' })
  } catch (e) {}
}

const delAddress = (item) => {
  uni.showModal({
    title: '提示', content: '确定删除该地址吗？',
    success: async (res) => {
      if (res.confirm) {
        await deleteAddress(item.id)
        addressList.value = addressList.value.filter(i => i.id !== item.id)
        uni.showToast({ title: '已删除', icon: 'success' })
      }
    }
  })
}

onLoad((options) => {
  isSelect.value = options.select === '1'
})
onShow(() => loadList())
</script>

<style scoped>
.address-page { background: #f5f5f5; min-height: 100vh; padding-bottom: 120rpx; }
.address-list { padding: 16rpx; }
.address-item { background: #fff; border-radius: 16rpx; padding: 24rpx; margin-bottom: 16rpx; }
.address-info { margin-bottom: 16rpx; }
.address-top { display: flex; align-items: center; gap: 16rpx; margin-bottom: 10rpx; }
.address-name { font-size: 28rpx; font-weight: bold; color: #333; }
.address-phone { font-size: 26rpx; color: #666; }
.default-tag { font-size: 20rpx; color: #ff6b35; border: 1rpx solid #ff6b35; padding: 2rpx 10rpx; border-radius: 4rpx; }
.address-detail { font-size: 26rpx; color: #666; line-height: 1.5; }
.address-actions { display: flex; border-top: 1rpx solid #f0f0f0; padding-top: 16rpx; gap: 30rpx; }
.action-item { display: flex; align-items: center; gap: 6rpx; font-size: 24rpx; color: #999; }
.empty-state { text-align: center; padding: 200rpx 0; }
.empty-text { font-size: 28rpx; color: #999; }
.add-btn { position: fixed; bottom: 30rpx; left: 30rpx; right: 30rpx; background: #ff6b35; color: #fff; text-align: center; padding: 28rpx; border-radius: 44rpx; font-size: 30rpx; z-index: 100; }
</style>