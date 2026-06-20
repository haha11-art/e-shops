<template>
  <div class="not-found-container">
    <el-card class="not-found-card">
      <div class="error-content">
        <h1 class="error-code">404</h1>
        <p class="error-message">页面不存在</p>
        <p class="error-description">抱歉，您访问的页面不存在或已被移除</p>
        <el-button type="primary" @click="goHome">返回首页</el-button>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'NotFound',
  methods: {
    goHome() {
      this.$router.push('/')
    }
  }
}
</script>

<style scoped>
.not-found-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 200px);
  padding: 40px;
}

.not-found-card {
  width: 500px;
  text-align: center;
}

.error-content {
  padding: 40px 20px;
}

.error-code {
  font-size: 120px;
  color: #f56c6c;
  margin: 0;
  line-height: 1.2;
  font-weight: bold;
}

.error-message {
  font-size: 28px;
  color: #303133;
  margin: 20px 0;
}

.error-description {
  font-size: 16px;
  color: #909399;
  margin-bottom: 30px;
}
</style>
