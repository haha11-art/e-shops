<template>
  <div class="promotion-tag" v-if="promotions && promotions.length > 0">
    <div class="promotion-header">
      <span class="promotion-icon">🏷️</span>
      <span class="promotion-title">促销活动</span>
    </div>
    <div class="promotion-list">
      <el-tag
        v-for="promo in promotions"
        :key="promo.id"
        :type="promo.tagType"
        :effect="promo.effect || 'dark'"
        size="large"
        class="promo-item"
      >
        {{ promo.icon }} {{ promo.text }}
      </el-tag>
    </div>
    <div class="promotion-discount" v-if="discount > 0">
      <span class="discount-label">已优惠</span>
      <span class="discount-amount">¥{{ discount }}</span>
    </div>
  </div>
</template>

<script>
/**
 * PromotionTag - 促销标签子组件
 * 
 * 功能：展示商品的促销活动标签列表
 * 父组件通过 props 传入促销信息，实现父→子单向数据流
 * 
 * @props {Array}  promotions - 促销标签数组，每项包含 {id, text, tagType, effect, icon}
 * @props {Number} discount   - 优惠金额（原价 - 现价）
 */
export default {
  name: 'PromotionTag',
  props: {
    /** 促销标签数组 */
    promotions: {
      type: Array,
      default: () => [],
      validator(value) {
        return value.every(p => p.text && p.tagType)
      }
    },
    /** 优惠金额 */
    discount: {
      type: Number,
      default: 0
    }
  }
}
</script>

<style scoped>
.promotion-tag {
  background: linear-gradient(135deg, #fff5f5, #fff0e6);
  border: 1px solid #ffccc7;
  border-radius: 8px;
  padding: 12px 16px;
  margin: 15px 0;
}
.promotion-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 10px;
}
.promotion-icon { font-size: 18px; }
.promotion-title { font-size: 14px; font-weight: bold; color: #e4393c; }
.promotion-list {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
.promo-item {
  font-size: 13px;
  letter-spacing: 0.5px;
}
.promotion-discount {
  margin-top: 10px;
  display: flex;
  align-items: center;
  gap: 6px;
}
.discount-label { font-size: 13px; color: #666; }
.discount-amount { font-size: 20px; font-weight: bold; color: #e4393c; }
</style>
