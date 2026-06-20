<template>
  <div class="order-success-container">
    <el-card class="success-card">
      <div class="success-content">
        <el-icon :size="80" color="#67c23a"><CircleCheck /></el-icon>
        <h1 class="success-title">下单成功</h1>
        <p class="success-message">感谢您的购买，订单已提交成功！</p>
        
        <div class="order-info" v-if="orderInfo">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="订单号">{{ orderInfo.orderNo }}</el-descriptions-item>
            <el-descriptions-item label="订单金额">¥{{ orderInfo.totalAmount }}</el-descriptions-item>
            <el-descriptions-item label="收货地址">{{ orderInfo.address }}</el-descriptions-item>
            <el-descriptions-item label="下单时间">{{ orderInfo.createTime }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="action-buttons">
          <el-button type="primary" @click="viewOrders">查看订单</el-button>
          <el-button @click="goHome">继续购物</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import { CircleCheck } from '@element-plus/icons-vue'

export default {
  name: 'OrderSuccess',
  components: { CircleCheck },
  data() {
    return {
      orderInfo: null
    }
  },
  created() {
    // 从路由参数获取订单信息
    const orderId = this.$route.query.orderId
    if (orderId) {
      // 这里可以调用API获取订单详情
      this.fetchOrderDetail(orderId)
    }
  },
  methods: {
    async fetchOrderDetail(orderId) {
      try {
        const { orderApi } = await import('../api')
        const res = await orderApi.getDetail(orderId)
        if (res.code === 200) {
          this.orderInfo = res.data
        }
      } catch (e) {
        console.error('获取订单详情失败:', e)
      }
    },
    viewOrders() {
      this.$router.push('/orders')
    },
    goHome() {
      this.$router.push('/')
    }
  }
}
</script>

<style scoped>
.order-success-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 200px);
  padding: 40px;
}

.success-card {
  width: 600px;
}

.success-content {
  text-align: center;
  padding: 40px 20px;
}

.success-title {
  font-size: 28px;
  color: #303133;
  margin: 20px 0;
}

.success-message {
  font-size: 16px;
  color: #909399;
  margin-bottom: 30px;
}

.order-info {
  margin: 30px 0;
  text-align: left;
}

.action-buttons {
  margin-top: 30px;
}

.action-buttons .el-button {
  margin: 0 10px;
}
</style>
