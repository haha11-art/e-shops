# 商品详情页 - 促销标签与倒计时子组件实现报告

## 一、实现思路

### 1.1 需求分析

在商品详情页（`ProductDetail.vue`，父组件）中添加两个子组件：
1. **PromotionTag**（促销标签）：展示商品的促销活动信息
2. **CountdownTimer**（倒计时）：显示限时优惠的倒计时

核心要求：**父组件向子组件传值**（通过 `props` 实现单向数据流）。

### 1.2 组件关系图

```
┌───────────────────────────────────────────────────────────┐
│            ProductDetail.vue（父组件）                      │
│                                                           │
│  • 加载商品详情数据（productService.getDetail）             │
│  • 计算促销信息：generatePromotionInfo()                   │
│  • 计算倒计时截止时间：generateCountdown()                  │
│                                                           │
│  ┌────────────────────┐   ┌──────────────────────────┐    │
│  │ PromotionTag       │   │ CountdownTimer           │    │
│  │ （促销标签子组件）  │   │ （倒计时子组件）          │    │
│  │                    │   │                          │    │
│  │ props:             │   │ props:                   │    │
│  │  • promotions[]    │   │  • endTime (截止时间)    │    │
│  │  • discount (优惠) │   │  • title (标题)          │    │
│  │                    │   │  • price (限时价)        │    │
│  │ 功能：             │   │                          │    │
│  │  • 渲染标签列表    │   │ 功能：                   │    │
│  │  • 折扣/满减/包邮  │   │  • 每秒更新倒计时       │    │
│  │  • 显示优惠金额    │   │  • 天:时:分:秒 显示     │    │
│  └────────────────────┘   │  • 到期自动停止         │    │
│                           └──────────────────────────┘    │
└───────────────────────────────────────────────────────────┘
```

### 1.3 关键设计点

#### （1）父→子传值（props）

父组件 `ProductDetail.vue` 在 `data()` 中维护促销信息，通过模板中的 `v-bind` 传给子组件：

```html
<!-- 父组件模板 -->
<PromotionTag :promotions="promotionInfo.promotions" :discount="promotionInfo.discount" />
<CountdownTimer :endTime="countdownEndTime" :title="countdownTitle" :price="Number(product.price)" />
```

子组件通过 `props` 选项声明接收：

```javascript
// PromotionTag 子组件
props: {
  promotions: { type: Array, default: () => [] },
  discount: { type: Number, default: 0 }
}

// CountdownTimer 子组件
props: {
  endTime: { type: [String, Number, Date], required: true },
  title: { type: String, default: '限时特惠' },
  price: { type: Number, default: 0 }
}
```

#### （2）促销信息动态生成

父组件根据商品的价格、销量等数据，动态计算促销标签：

| 条件 | 促销标签 | 标签类型 |
|------|---------|---------|
| 有折扣（原价 > 现价） | 🔥 X折 | danger（红色） |
| 价格 ≥ 5000 | 🎁 满5000减200 | warning（橙色） |
| 价格 ≥ 1000 | 🎁 满1000减50 | warning（橙色） |
| 价格 ≥ 100 | 🎁 满100减10 | warning（橙色） |
| 销量 > 5000 | 🏆 爆款热销 | primary（蓝色） |
| 始终显示 | ✅ 7天无理由退换 | success（绿色） |
| 价格 ≥ 99 | 📦 包邮 | success（绿色） |

#### （3）倒计时机制

- 父组件计算截止时间（当前时间 + 2天）
- 子组件 `CountdownTimer` 在 `mounted` 中启动 `setInterval`，每秒更新
- 在 `beforeUnmount` 中清除定时器，防止内存泄漏
- 倒计时结束时通过 `$emit('expired')` 通知父组件

---

## 二、核心代码

### 2.1 促销标签子组件（`components/PromotionTag.vue`）

**文件路径**：`D:\e-commerce\frontend\src\components\PromotionTag.vue`（90行）

```vue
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
export default {
  name: 'PromotionTag',
  props: {
    promotions: {
      type: Array,
      default: () => [],
      validator(value) {
        return value.every(p => p.text && p.tagType)
      }
    },
    discount: {
      type: Number,
      default: 0
    }
  }
}
</script>
```

### 2.2 倒计时子组件（`components/CountdownTimer.vue`）

**文件路径**：`D:\e-commerce\frontend\src\components\CountdownTimer.vue`（180行）

```vue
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
      <!-- 时:分:秒 同理 -->
    </div>
    <div class="countdown-expired" v-else>
      <el-tag type="info" size="large">活动已结束</el-tag>
    </div>
  </div>
</template>

<script>
export default {
  name: 'CountdownTimer',
  props: {
    endTime: { type: [String, Number, Date], required: true },
    title: { type: String, default: '限时特惠' },
    price: { type: Number, default: 0 }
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
    if (this.timer) { clearInterval(this.timer); this.timer = null }
  },
  methods: {
    calcTimeLeft() {
      const diff = new Date(this.endTime).getTime() - Date.now()
      if (diff <= 0) {
        this.expired = true
        clearInterval(this.timer)
        this.$emit('expired')
        return
      }
      this.timeLeft = {
        days: String(Math.floor(diff / 86400000)).padStart(2, '0'),
        hours: String(Math.floor((diff % 86400000) / 3600000)).padStart(2, '0'),
        minutes: String(Math.floor((diff % 3600000) / 60000)).padStart(2, '0'),
        seconds: String(Math.floor((diff % 60000) / 1000)).padStart(2, '0')
      }
    }
  }
}
</script>
```

### 2.3 父组件关键代码（`views/ProductDetail.vue`）

**文件路径**：`D:\e-commerce\frontend\src\views\ProductDetail.vue`（228行）

```javascript
// 导入子组件
import PromotionTag from '../components/PromotionTag.vue'
import CountdownTimer from '../components/CountdownTimer.vue'

export default {
  components: { PromotionTag, CountdownTimer },  // 注册子组件
  data() {
    return {
      product: null,
      promotionInfo: { promotions: [], discount: 0 },  // 传给 PromotionTag
      countdownEndTime: null,    // 传给 CountdownTimer
      countdownTitle: '限时特惠'  // 传给 CountdownTimer
    }
  },
  methods: {
    async loadProduct() {
      const res = await productService.getDetail(this.$route.params.id)
      if (res.code === 200) {
        this.product = res.data
        this.generatePromotionInfo()  // 计算促销信息
        this.generateCountdown()      // 计算倒计时
      }
    },
    generatePromotionInfo() {
      // 根据 price、originalPrice、salesCount 生成促销标签数组
      // ... （见完整代码）
      this.promotionInfo = { promotions, discount }
    },
    generateCountdown() {
      const endTime = new Date()
      endTime.setDate(endTime.getDate() + 2)
      this.countdownEndTime = endTime.toISOString()
    }
  }
}
```

---

## 三、运行截图

### 测试环境
- **前端地址**：http://localhost:5175
- **运行模式**：Mock模式（无需后端）

### 截图操作指南

#### 截图1：高价商品详情（iPhone - 展示完整促销+倒计时）

**操作步骤**：
1. 访问 `http://localhost:5175/products/1`
2. 页面显示 iPhone 15 Pro Max 详情页

**预期效果**：
- 🏷️ **促销标签区**：🔥9折 | 🎁满5000减200 | 🏆爆款热销 | ✅7天无理由退换 | 📦包邮
- 💰 **已优惠**：¥1000
- ⏰ **倒计时**：深色面板显示 "02天 XX时 XX分 XX秒"，标题为"🔥 限时闪购 · 大额优惠"
- 限时价：¥9999（金色大字）

#### 截图2：低价商品详情（笔记本 - 展示不同促销组合）

**操作步骤**：
1. 访问 `http://localhost:5175/products/44`
2. 页面显示 国誉 B5活页笔记本 详情页

**预期效果**：
- 🏷️ **促销标签区**：🔥7折 | ✅7天无理由退换
- 💰 **已优惠**：¥20
- ⏰ **倒计时**：标题为"⏰ 限时优惠"

#### 截图3：中等价格商品（机械键盘）

**操作步骤**：
1. 访问 `http://localhost:5175/products/14`
2. 页面显示 Keychron K8 Pro 机械键盘

**预期效果**：
- 🏷️ **促销标签区**：🔥9折 | 🎁满100减10 | ✅7天无理由退换 | 📦包邮
- ⏰ **倒计时**：标题为"⏰ 限时优惠"

---

## 四、完成此任务的所有AI提问内容

### 问题1：Vue 父组件如何向子组件传值？

**回答**：

通过 `props` 机制实现。具体步骤：

1. **子组件声明 props**：在 `props` 选项中定义接收的属性名、类型、默认值和校验器
2. **父组件绑定数据**：在模板中使用 `v-bind`（简写 `:`）将父组件的数据绑定到子组件的 props

```html
<!-- 父组件 ProductDetail.vue -->
<PromotionTag :promotions="promotionInfo.promotions" :discount="promotionInfo.discount" />
```

```javascript
// 子组件 PromotionTag.vue
props: {
  promotions: { type: Array, default: () => [] },
  discount: { type: Number, default: 0 }
}
```

数据流向是**单向的**：父→子。子组件不应直接修改 props 的值。

### 问题2：为什么选择 props 而不是 Vuex/Pinia 来传递促销信息？

**回答**：

- **数据仅父子间传递**：促销信息只在 `ProductDetail` → `PromotionTag/CountdownTimer` 之间流动，不涉及跨层级或跨页面共享
- **简单场景无需状态管理**：引入 Vuex/Pinia 会增加复杂度，props 完全满足需求
- **单向数据流更清晰**：props 的单向绑定让数据流向一目了然，便于调试和维护
- **Vue 官方推荐**：对于父子组件通信，props 是官方推荐的标准方式

### 问题3：CountdownTimer 子组件如何保证定时器不泄漏？

**回答**：

通过生命周期钩子管理定时器：

```javascript
mounted() {
  this.timer = setInterval(() => this.calcTimeLeft(), 1000)
},
beforeUnmount() {
  if (this.timer) {
    clearInterval(this.timer)
    this.timer = null
  }
}
```

- **mounted**：组件挂载后启动定时器
- **beforeUnmount**：组件销毁前清除定时器
- 倒计时结束时也会主动清除定时器并 emit `expired` 事件
- 使用 `this.timer` 引用便于精确控制

### 问题4：促销信息是如何根据商品数据动态生成的？

**回答**：

父组件在 `generatePromotionInfo()` 方法中根据商品的价格和销量计算：

| 判断条件 | 生成标签 | 说明 |
|---------|---------|------|
| `originalPrice > price` | "X折" | 计算折扣率 = 现价/原价 × 10 |
| `price >= 5000` | "满5000减200" | 高价商品大额满减 |
| `price >= 1000` | "满1000减50" | 中等价格满减 |
| `price >= 100` | "满100减10" | 低价商品满减 |
| `salesCount > 5000` | "爆款热销" | 高销量商品标记 |
| 始终显示 | "7天无理由退换" | 服务保障 |
| `price >= 99` | "包邮" | 满额包邮 |

优惠金额 = `originalPrice - price`

### 问题5：子组件 CountdownTimer 如何通知父组件倒计时结束？

**回答**：

通过 `$emit` 触发自定义事件：

```javascript
// 子组件 CountdownTimer
calcTimeLeft() {
  if (diff <= 0) {
    this.expired = true
    clearInterval(this.timer)
    this.$emit('expired')  // 触发 expired 事件
  }
}
```

```html
<!-- 父组件 ProductDetail -->
<CountdownTimer @expired="onCountdownExpired" />
```

父组件通过 `@expired` 监听事件，执行 `onCountdownExpired()` 回调方法。

这实现了**子→父通信**（与 props 的父→子传值互补）。

### 问题6：props 的 validator 校验器有什么作用？

**回答**：

validator 是 Vue 提供的 props 校验机制，用于在开发阶段捕获不合法的数据传入：

```javascript
props: {
  promotions: {
    type: Array,
    validator(value) {
      return value.every(p => p.text && p.tagType)
    }
  }
}
```

- 如果父组件传入的 promotions 数组中有某项缺少 `text` 或 `tagType`，Vue 会在控制台输出警告
- 不影响运行，但帮助开发者发现数据问题
- 类似 TypeScript 的类型检查，但更灵活

### 问题7：为什么要同时修改 ProductDetail 的数据源为 productService？

**回答**：

原代码使用 `productApi`（直接请求后端 `/api/products/:id`），在 Mock 模式下无法工作。

修改为 `productService`（来自 `request.js`），可以：
- **自动适配 Mock/API 模式**：`USE_MOCK = true` 时使用本地数据，`false` 时请求后端
- **复用已有封装**：`request.js` 已封装好拦截器、错误处理、Token 管理
- **前端独立运行**：无需启动后端即可测试商品详情页和子组件

### 问题8：如何实现不同商品显示不同的促销信息和倒计时标题？

**回答**：

父组件根据商品数据动态计算，子组件只负责展示：

| 商品类型 | 促销标签数量 | 倒计时标题 |
|---------|------------|-----------|
| iPhone（¥9999，销量5832） | 5个标签 | 🔥 限时闪购 · 大额优惠 |
| MacBook（¥14999） | 4个标签 | 🔥 限时闪购 · 大额优惠 |
| 机械键盘（¥599） | 4个标签 | ⏰ 限时优惠 |
| 笔记本（¥49） | 2个标签 | ⏰ 限时优惠 |

这种设计符合"**智能组件 + 木偶组件**"模式：父组件负责逻辑，子组件负责渲染。

---

## 五、总结

### 5.1 文件清单

| 文件路径 | 说明 | 行数 |
|---------|------|-----|
| `frontend/src/components/PromotionTag.vue` | 促销标签子组件 | 90 |
| `frontend/src/components/CountdownTimer.vue` | 倒计时子组件 | 180 |
| `frontend/src/views/ProductDetail.vue` | 商品详情父组件（修改） | 228 |

**新增代码量**：约 498 行

### 5.2 技术要点

1. **props 单向数据流**：父→子传值的标准方式
2. **$emit 事件**：子→父通信（倒计时结束通知）
3. **生命周期管理**：`mounted` 启动定时器，`beforeUnmount` 清除
4. **动态数据计算**：父组件根据商品属性生成不同的促销信息
5. **组件解耦**：子组件不知道数据来源，只关心 props 展示

### 5.3 验收标准

- ✅ PromotionTag 子组件正确展示促销标签列表
- ✅ CountdownTimer 子组件每秒更新倒计时
- ✅ 父组件通过 props 向两个子组件传递不同数据
- ✅ 不同商品显示不同的促销组合和倒计时标题
- ✅ 倒计时结束自动停止并通知父组件
- ✅ Mock 模式下前端可独立运行

---

**文档版本**：v1.0
**最后更新**：2026年6月14日
