import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/utils/request'

export const useCartStore = defineStore('cart', () => {
  const count = ref(0)

  async function fetchCount() {
    try {
      const res = await request({ url: '/cart/count', method: 'GET' })
      count.value = res.data?.count || 0
    } catch {
      // ignore
    }
  }

  function increment(n = 1) {
    count.value += n
  }

  function decrement(n = 1) {
    count.value = Math.max(0, count.value - n)
  }

  function setCount(n) {
    count.value = n
  }

  return { count, fetchCount, increment, decrement, setCount }
})
