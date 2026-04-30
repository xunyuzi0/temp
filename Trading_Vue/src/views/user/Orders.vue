<template>
  <div class="page-wrapper">
    <div class="section-header">
      <div class="title">我的订单</div>
      <div class="subtitle">查看您的交易记录与订单状态</div>
    </div>

    <div class="orders-card">
      <el-tabs v-model="activeName" class="custom-tabs">
        <el-tab-pane label="我买入的" name="first">
          <BuyOrders />
        </el-tab-pane>
        <el-tab-pane label="我卖出的" name="second">
          <MyOrders />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script>
import BuyOrders from '@/views/user/BuyOrders'
import MyOrders from '@/views/user/MyOrders'
export default {
  components: {
    BuyOrders,
    MyOrders,
  },
  name: 'Orders',
  data() {
    return {
      activeName: 'first',
    }
  },
  methods: {},
}
</script>

<style scoped lang="scss">
.page-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', Arial, sans-serif;
}

.section-header {
  margin-bottom: 30px;
  .title {
    font-size: 28px;
    font-weight: 700;
    color: #333;
    margin-bottom: 8px;
  }
  .subtitle {
    font-size: 14px;
    color: #999;
  }
}

.orders-card {
  background: #fff;
  border-radius: 20px;
  padding: 10px 30px 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  min-height: 600px;
}

/* 深度定制 Element UI Tabs */
::v-deep .el-tabs__nav-wrap::after {
  height: 1px;
  background-color: #f0f0f0;
}
::v-deep .el-tabs__item {
  font-size: 16px;
  color: #666;
  height: 60px;
  line-height: 60px;
  font-weight: 500;
  &.is-active {
    color: #333;
    font-weight: 700;
  }
  &:hover {
    color: #333;
  }
}
::v-deep .el-tabs__active-bar {
  background-color: #ffda44;
  height: 3px;
  border-radius: 3px;
}
</style>
