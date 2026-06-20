<template>
  <div class="countdown-timer" v-if="endTime">
    <div class="countdown-header">
      <span class="countdown-icon">⏰</span>
      <span class="countdown-title">{{ title }}</span>
    </div>
    <div class="countdown-body" v-if="!expired">
      <div class="time-block">
        <span class="time-value">{{ timeLeft.days }}</span>
        <span class="time-label">天</span>
      </div>
      <span class="time-sep">:</span>
      <div class="time-block">
        <span class="time-value">{{ timeLeft.hours }}</span>
        <span class="time-label">时</span>
      </div>
      <span class="time-sep">:</span>
      <div class="time-block">
        <span class="time-value">{{ timeLeft.minutes }}</span>
        <span class="time-label">分</span>
      </div>
      <span class="time-sep">:</span>
      <div class="time-block">
        <span class="time-value">{{ timeLeft.seconds }}</span>
        <span class="time-label">秒</span>
      </div>
    </div>
    <div class="countdown-expired" v-else>
      <el-tag type="info" size="large">活动已结束</el-tag>
    </div>
    <div class="countdown-price" v-if="price > 0 && !expired">
      <span class="promo-price-label">限时价</span>
      <span class="promo-price-value">¥{{ price }}</span>
    </div>
  </div>
</template>

<script>
/**
 * CountdownTimer - 倒计时子组件
 * 
 * 功能：显示促销活动的倒计时，每秒更新一次
 * 父组件通过 props 传入截止时间，组件内部自动计算剩余时间
 * 
 * @props {String|Number|Date} endTime - 活动截止时间
 * @props {String}  title     - 倒计时标题（默认"限时特惠"）
 * @props {Number}  price     - 限时价格
 * 
 * @emits {expired} 倒计时结束时触发
 */
export default {
  name: 'CountdownTimer',
  props: {
    /** 活动截止时间 */
    endTime: {
      type: [String, Number, Date],
      required: true
    },
    /** 倒计时标题 */
    title: {
      type: String,
      default: '限时特惠'
    },
    /** 限时价格 */
    price: {
      type: Number,
      default: 0
    }
  },
  emits: ['expired'],
  data() {
    return {
      timeLeft: { days: '00', hours: '00', minutes: '00', seconds: '00' },
      expired: false,
      timer: null
    }
  },
  mounted() {
    this.calcTimeLeft()
    this.timer = setInterval(() => this.calcTimeLeft(), 1000)
  },
  beforeUnmount() {
    if (this.timer) {
      clearInterval(this.timer)
      this.timer = null
    }
  },
  methods: {
    /** 计算剩余时间 */
    calcTimeLeft() {
      const end = new Date(this.endTime).getTime()
      const now = Date.now()
      const diff = end - now

      if (diff <= 0) {
        this.expired = true
        this.timeLeft = { days: '00', hours: '00', minutes: '00', seconds: '00' }
        if (this.timer) {
          clearInterval(this.timer)
          this.timer = null
        }
        this.$emit('expired')
        return
      }

      const days = Math.floor(diff / (1000 * 60 * 60 * 24))
      const hours = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60))
      const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60))
      const seconds = Math.floor((diff % (1000 * 60)) / 1000)

      this.timeLeft = {
        days: String(days).padStart(2, '0'),
        hours: String(hours).padStart(2, '0'),
        minutes: String(minutes).padStart(2, '0'),
        seconds: String(seconds).padStart(2, '0')
      }
    }
  }
}
</script>

<style scoped>
.countdown-timer {
  background: linear-gradient(135deg, #1a1a2e, #16213e);
  border-radius: 8px;
  padding: 14px 18px;
  margin: 15px 0;
  color: white;
}
.countdown-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 12px;
}
.countdown-icon { font-size: 18px; }
.countdown-title { font-size: 15px; font-weight: bold; color: #ffd700; }
.countdown-body {
  display: flex;
  align-items: center;
  gap: 6px;
}
.time-block {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.time-value {
  background: #e4393c;
  color: white;
  font-size: 22px;
  font-weight: bold;
  padding: 4px 10px;
  border-radius: 4px;
  min-width: 42px;
  text-align: center;
  font-family: 'Courier New', monospace;
}
.time-label {
  font-size: 11px;
  color: #aaa;
  margin-top: 4px;
}
.time-sep {
  font-size: 22px;
  font-weight: bold;
  color: #ffd700;
  margin-bottom: 16px;
}
.countdown-expired { margin-top: 8px; }
.countdown-price {
  margin-top: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}
.promo-price-label { font-size: 13px; color: #aaa; }
.promo-price-value { font-size: 26px; font-weight: bold; color: #ffd700; }
</style>
