import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

/**
 * 购物车状态管理 Store
 * 功能：添加商品、删除商品、修改数量、计算总价、清空购物车
 */
export const useCartStore = defineStore('cart', () => {
  // 购物车商品列表
  const items = ref([])

  // 计算属性：购物车商品总数
  const totalCount = computed(() => {
    return items.value.reduce((sum, item) => sum + item.quantity, 0)
  })

  // 计算属性：购物车总金额
  const totalPrice = computed(() => {
    return items.value.reduce((sum, item) => {
      return sum + (item.price * item.quantity)
    }, 0)
  })

  /**
   * 添加商品到购物车
   * @param {Object} product - 商品信息（包含 id, name, price, imageUrl 等）
   * @param {Number} quantity - 数量，默认为1
   */
  function addToCart(product, quantity = 1) {
    const existingItem = items.value.find(item => item.id === product.id)
    
    if (existingItem) {
      // 如果商品已存在，增加数量
      existingItem.quantity += quantity
    } else {
      // 如果商品不存在，添加新商品
      items.value.push({
        id: product.id,
        name: product.name,
        price: product.price,
        originalPrice: product.originalPrice || product.price,
        imageUrl: product.imageUrl,
        quantity: quantity,
        selected: true  // 默认选中
      })
    }
  }

  /**
   * 从购物车移除商品
   * @param {Number} productId - 商品ID
   */
  function removeFromCart(productId) {
    const index = items.value.findIndex(item => item.id === productId)
    if (index !== -1) {
      items.value.splice(index, 1)
    }
  }

  /**
   * 更新商品数量
   * @param {Number} productId - 商品ID
   * @param {Number} quantity - 新的数量
   */
  function updateQuantity(productId, quantity) {
    const item = items.value.find(item => item.id === productId)
    if (item && quantity > 0) {
      item.quantity = quantity
    }
  }

  /**
   * 切换商品选中状态
   * @param {Number} productId - 商品ID
   */
  function toggleSelected(productId) {
    const item = items.value.find(item => item.id === productId)
    if (item) {
      item.selected = !item.selected
    }
  }

  /**
   * 全选/取消全选
   * @param {Boolean} selected - 是否全选
   */
  function selectAll(selected) {
    items.value.forEach(item => {
      item.selected = selected
    })
  }

  /**
   * 清空购物车
   */
  function clearCart() {
    items.value = []
  }

  /**
   * 获取选中的商品列表
   */
  const selectedItems = computed(() => {
    return items.value.filter(item => item.selected)
  })

  /**
   * 计算选中商品的总价
   */
  const selectedTotalPrice = computed(() => {
    return selectedItems.value.reduce((sum, item) => {
      return sum + (item.price * item.quantity)
    }, 0)
  })

  return {
    items,
    totalCount,
    totalPrice,
    selectedItems,
    selectedTotalPrice,
    addToCart,
    removeFromCart,
    updateQuantity,
    toggleSelected,
    selectAll,
    clearCart
  }
})
