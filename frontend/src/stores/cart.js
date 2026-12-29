import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getCart } from '@/api/cart'

export const useCartStore = defineStore('cart', () => {
  const count = ref(0)

  async function refreshCount() {
    try {
      const items = await getCart()
      count.value = items.length
    } catch {
      count.value = 0
    }
  }

  return { count, refreshCount }
})
