<template>
  <div class="product-detail" v-if="product">
    <el-card>
      <el-row :gutter="40">
        <!-- 商品图片 -->
        <el-col :span="10">
          <img :src="product.imageUrl" :alt="product.name" class="detail-img" />
        </el-col>
        <!-- 商品信息 -->
        <el-col :span="14">
          <h2 class="detail-name">{{ product.name }}</h2>
          <p class="detail-desc">{{ product.description }}</p>

          <!-- ★ 促销标签子组件（父→子传值：promotions + discount） -->
          <PromotionTag
            :promotions="promotionInfo.promotions"
            :discount="promotionInfo.discount"
          />

          <div class="price-section">
            <span class="detail-price">¥{{ product.price }}</span>
            <span class="detail-original" v-if="product.originalPrice">¥{{ product.originalPrice }}</span>
          </div>

          <!-- ★ 倒计时子组件（父→子传值：endTime + title + price） -->
          <CountdownTimer
            :endTime="countdownEndTime"
            :title="countdownTitle"
            :price="Number(product.price)"
            @expired="onCountdownExpired"
          />

          <el-descriptions :column="2" border>
            <el-descriptions-item label="品牌">{{ product.brand || '-' }}</el-descriptions-item>
            <el-descriptions-item label="分类">{{ product.category?.name || getCategoryName() }}</el-descriptions-item>
            <el-descriptions-item label="库存">{{ product.stock || '充足' }} 件</el-descriptions-item>
            <el-descriptions-item label="销量">{{ product.salesCount || 0 }} 件</el-descriptions-item>
          </el-descriptions>

          <div class="buy-section">
            <span>数量：</span>
            <el-input-number v-model="quantity" :min="1" :max="product.stock || 99" />
            <el-button type="primary" size="large" @click="addToCart" style="margin-left: 20px;">
              🛒 加入购物车
            </el-button>
            <el-button type="danger" size="large" @click="buyNow">
              立即购买
            </el-button>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script>
import { productService } from '../utils/request'
import { useCartStore } from '../stores/cart'
import { ElMessage } from 'element-plus'
import PromotionTag from '../components/PromotionTag.vue'
import CountdownTimer from '../components/CountdownTimer.vue'

export default {
  /** 注册子组件 */
  components: {
    PromotionTag,
    CountdownTimer
  },
  data() {
    return {
      product: null,
      quantity: 1,
      loading: false,
      /** 促销信息（传给 PromotionTag 子组件） */
      promotionInfo: {
        promotions: [],
        discount: 0
      },
      /** 倒计时截止时间（传给 CountdownTimer 子组件） */
      countdownEndTime: null,
      /** 倒计时标题 */
      countdownTitle: '限时特惠'
    }
  },
  async created() {
    await this.loadProduct()
  },
  methods: {
    /** 加载商品详情 */
    async loadProduct() {
      try {
        const res = await productService.getDetail(this.$route.params.id)
        if (res.code === 200) {
          this.product = res.data
          // 加载完成后生成促销信息和倒计时
          this.generatePromotionInfo()
          this.generateCountdown()
        }
      } catch (e) {
        console.error('加载商品详情失败', e)
      }
    },

    /**
     * 根据商品数据生成促销标签
     * 父组件计算促销信息，通过 props 传给 PromotionTag 子组件
     */
    generatePromotionInfo() {
      if (!this.product) return
      const price = Number(this.product.price)
      const originalPrice = Number(this.product.originalPrice) || 0
      const discount = originalPrice > price ? Math.round((originalPrice - price) * 100) / 100 : 0
      const discountRate = originalPrice > 0 ? Math.round((price / originalPrice) * 10) : 10

      const promotions = []

      // 折扣标签
      if (discount > 0) {
        promotions.push({
          id: 1, text: `${discountRate}折`, tagType: 'danger', effect: 'dark', icon: '🔥'
        })
      }

      // 满减活动（根据价格区间）
      if (price >= 5000) {
        promotions.push({ id: 2, text: '满5000减200', tagType: 'warning', effect: 'dark', icon: '🎁' })
      } else if (price >= 1000) {
        promotions.push({ id: 3, text: '满1000减50', tagType: 'warning', effect: 'dark', icon: '🎁' })
      } else if (price >= 100) {
        promotions.push({ id: 4, text: '满100减10', tagType: 'warning', effect: 'dark', icon: '🎁' })
      }

      // 热销标签
      if (this.product.salesCount > 5000) {
        promotions.push({ id: 5, text: '爆款热销', tagType: '', effect: 'dark', icon: '🏆' })
      }

      // 服务保障
      promotions.push({ id: 6, text: '7天无理由退换', tagType: 'success', effect: 'plain', icon: '✅' })

      // 包邮
      if (price >= 99) {
        promotions.push({ id: 7, text: '包邮', tagType: 'success', effect: 'plain', icon: '📦' })
      }

      this.promotionInfo = { promotions, discount }
    },

    /**
     * 生成倒计时截止时间
     * 父组件计算截止时间，通过 props 传给 CountdownTimer 子组件
     */
    generateCountdown() {
      const now = new Date()
      const endTime = new Date(now)
      endTime.setDate(endTime.getDate() + 2)  // 2天后截止
      endTime.setHours(23, 59, 59, 0)
      this.countdownEndTime = endTime.toISOString()

      // 根据价格设置不同标题
      if (this.product && Number(this.product.price) >= 5000) {
        this.countdownTitle = '🔥 限时闪购 · 大额优惠'
      } else if (this.product && Number(this.product.price) >= 1000) {
        this.countdownTitle = '⚡ 限时特惠'
      } else {
        this.countdownTitle = '⏰ 限时优惠'
      }
    },

    /** 倒计时结束回调 */
    onCountdownExpired() {
      console.log('促销活动已结束')
    },

    /** 获取分类名称（Mock模式兼容） */
    getCategoryName() {
      if (!this.product) return '-'
      const map = { 1:'手机数码', 2:'电脑办公', 3:'家用电器', 4:'服饰鞋包', 5:'食品生鲜', 6:'图书文具' }
      return map[this.product.categoryId] || '-'
    },

    async addToCart() {
      // 使用 Pinia store 添加商品到购物车
      this.cartStore.addToCart(this.product, this.quantity)
      ElMessage.success('已添加到购物车')
    },
    async buyNow() {
      // 使用 Pinia store 添加商品到购物车，然后跳转
      this.cartStore.addToCart(this.product, this.quantity)
      this.$router.push('/cart')
    }
  },
  setup() {
    const cartStore = useCartStore()
    return { cartStore }
  }
}
</script>

<style scoped>
.detail-img { width: 100%; height: 400px; object-fit: cover; border-radius: 8px; }
.detail-name { font-size: 22px; margin-bottom: 10px; }
.detail-desc { color: #666; margin-bottom: 15px; line-height: 1.6; }
.price-section { background: #fff3e0; padding: 15px; border-radius: 4px; margin-bottom: 20px; }
.detail-price { color: #e4393c; font-size: 28px; font-weight: bold; }
.detail-original { color: #999; text-decoration: line-through; margin-left: 15px; font-size: 16px; }
.buy-section { margin-top: 25px; display: flex; align-items: center; }
</style>
