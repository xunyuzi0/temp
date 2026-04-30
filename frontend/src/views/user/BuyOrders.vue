<template>
  <div class="orders-container">
    <!-- 头部筛选工具栏 -->
    <div class="filter-bar">
      <div class="left-info">
        <i class="el-icon-s-order"></i>
        <span>共 {{ orders.length }} 笔订单</span>
      </div>
      <div class="right-tools">
        <el-select
          v-model="selectedStatus"
          placeholder="全部状态"
          clearable
          @change="fetchOrders"
          size="small"
          class="filter-select"
        >
          <el-option label="未付款" :value="1"></el-option>
          <el-option label="已付款" :value="2"></el-option>
          <el-option label="退款申请中" :value="3"></el-option>
          <el-option label="已退款" :value="4"></el-option>
        </el-select>
        <div class="search-box">
          <input
            type="text"
            v-model="ordersQueryDto.code"
            placeholder="搜索订单号..."
            @input="fetchOrders"
          />
          <i class="el-icon-search"></i>
        </div>
      </div>
    </div>

    <!-- 订单列表 -->
    <div class="order-list" v-loading="loading">
      <el-empty
        v-if="!loading && orders.length === 0"
        description="暂无买入订单"
        :image-size="200"
      ></el-empty>

      <div class="order-item" v-for="(order, index) in orders" :key="index">
        <!-- 头部：单号与状态 -->
        <div class="item-header">
          <div class="info-left">
            <span class="label">订单号：</span>
            <span class="code">{{ order.code }}</span>
            <span class="time">{{ order.createTime }}</span>
          </div>
          <div class="status-badge" :class="statusClass(order)">
            {{ statusLabel(order) }}
          </div>
        </div>

        <!-- 内容：商品与金额 -->
        <div class="item-body">
          <div class="product-cover">
            <img :src="parseImgUrl(order.productCover)" alt="商品图" />
          </div>
          <div class="product-detail">
            <div class="name">{{ order.productName }}</div>
            <div class="seller">
              <i class="el-icon-user"></i> 卖家：{{ order.sellUserName }}
            </div>
            <div class="seller">
              <i class="el-icon-phone"></i> 手机：{{ order.receiverPhone }}
            </div>
            <div class="seller">
              <i class="el-icon-location-outline"></i> 地址：{{
                order.addressSnapshot
              }}
            </div>
            <div class="remark" v-if="order.detail">
              备注：{{ order.detail }}
            </div>
          </div>
          <div class="price-col">
            <div class="price">¥{{ order.buyPrice }}</div>
            <div class="count">x{{ order.buyNumber }}</div>
            <div class="total">
              总计：<span
                >¥{{ (order.buyPrice * order.buyNumber).toFixed(2) }}</span
              >
            </div>
          </div>
        </div>

        <!-- 底部：操作按钮 -->
        <div class="item-footer">
          <div class="actions">
            <!-- 未付款 -->
            <button
              v-if="order.tradeStatus === false"
              class="btn btn-primary"
              @click="pay(order)"
            >
              立即付款
            </button>

            <!-- 已付款 -->
            <button
              v-else-if="
                order.tradeStatus === true && order.refundStatus === false
              "
              class="btn btn-outline"
              @click="applyRefund(order)"
            >
              申请退款
            </button>

            <!-- 退款中 -->
            <button
              v-else-if="
                order.refundStatus === true && order.refundConfirm === false
              "
              class="btn btn-disabled"
              disabled
            >
              退款处理中
            </button>

            <!-- 退款成功 -->
            <button
              v-else-if="order.refundConfirm === true"
              class="btn btn-disabled"
              disabled
            >
              退款成功
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'BuyOrders',
  data() {
    return {
      // 订单信息
      orders: [],
      // 查询参数
      ordersQueryDto: {},
      // 选中的订单状态
      selectedStatus: null,
      loading: false,
    }
  },
  created() {
    this.fetchOrders()
  },
  methods: {
    /**
     * 获取订单列表
     */
    fetchOrders() {
      this.loading = true
      // 根据选中的状态设置查询条件
      const queryParams = { ...this.ordersQueryDto }

      // 清空之前的查询条件
      delete queryParams.tradeStatus
      delete queryParams.refundStatus
      delete queryParams.refundConfirm

      // 根据选中的状态设置相应的查询条件
      if (this.selectedStatus) {
        switch (this.selectedStatus) {
          case 1: // 未付款
            queryParams.tradeStatus = false
            break
          case 2: // 已付款
            queryParams.tradeStatus = true
            queryParams.refundStatus = false
            break
          case 3: // 退款申请中
            queryParams.tradeStatus = true
            queryParams.refundStatus = true
            queryParams.refundConfirm = false
            break
          case 4: // 已退款
            queryParams.tradeStatus = true
            queryParams.refundStatus = true
            queryParams.refundConfirm = true
            break
        }
      }

      // 发起请求
      this.$axios
        .post(`/orders/queryByUserBuy`, queryParams)
        .then(res => {
          // 解构响应数据
          const { data } = res
          if (data.code === 200) {
            this.orders = data.data
          }
        })
        .catch(error => {
          console.error('订单加载异常:', error)
        })
        .finally(() => {
          this.loading = false
        })
    },

    /**
     * 支付操作
     *
     * @param order 订单信息
     */
    pay(order) {
      // 确认对话框
      this.$confirm(
        '确认付款 ¥' + (order.buyPrice * order.buyNumber).toFixed(2) + ' 吗？',
        '模拟支付',
        {
          confirmButtonText: '确认支付',
          cancelButtonText: '取消',
          type: 'warning',
        },
      )
        .then(() => {
          const Orders = {
            id: order.id,
            tradeStatus: true,
          }
          // 发起请求
          this.$axios
            .put(`/orders/update`, Orders)
            .then(res => {
              // 解构响应数据
              const { data } = res
              if (data.code === 200) {
                this.$notify({
                  title: '支付操作',
                  message: data.msg,
                  type: 'success',
                  duration: 1500,
                })
                this.fetchOrders()
              }
            })
            .catch(error => {
              console.error('支付异常:', error)
            })
        })
        .catch(() => {
          // 用户取消
        })
    },

    /**
     * 申请退款操作
     */
    applyRefund(order) {
      this.$confirm('确认要对该订单发起退款申请吗？', '申请退款', {
        confirmButtonText: '申请退款',
        cancelButtonText: '取消',
        type: 'warning',
      })
        .then(() => {
          const Orders = {
            id: order.id,
            refundStatus: true,
          }
          // 发起请求
          this.$axios
            .put(`/orders/update`, Orders)
            .then(res => {
              // 解构响应数据
              const { data } = res
              if (data.code === 200) {
                this.$notify({
                  title: '支付操作',
                  message: data.msg,
                  type: 'success',
                  duration: 1500,
                })
                this.fetchOrders()
              }
            })
            .catch(error => {
              console.error('退款申请异常:', error)
            })
        })
        .catch(() => {})
    },

    /**
     * 状态标签文案映射
     *
     * @param order 订单信息
     */
    statusLabel(order) {
      if (order.refundConfirm === true) return '退款成功'
      if (order.refundStatus === true) return '退款申请中'
      if (order.tradeStatus === true) return '已付款'
      return '待付款'
    },

    /**
     * 状态标签类型映射
     *
     * @param order 订单信息
     */
    statusClass(order) {
      if (order.refundConfirm === true) return 'status-success'
      if (order.refundStatus === true) return 'status-warning'
      if (order.tradeStatus === true) return 'status-primary'
      return 'status-danger'
    },

    /**
     * 解析图片地址,返回第一个图片地址
     */
    parseImgUrl(imgUrl) {
      if (imgUrl) {
        const imgArr = imgUrl.split(',')
        return imgArr[0]
      }
      return '' // 无图片时返回空字符串
    },
  },
}
</script>

<style scoped lang="scss">
.orders-container {
  padding-top: 10px;
}

/* 筛选栏 */
.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;

  .left-info {
    font-size: 14px;
    color: #666;
    display: flex;
    align-items: center;
    gap: 6px;
  }

  .right-tools {
    display: flex;
    gap: 12px;

    .filter-select {
      width: 140px;
    }

    .search-box {
      display: flex;
      align-items: center;
      background: #f5f7fa;
      border-radius: 20px;
      padding: 0 12px;
      width: 200px;
      border: 1px solid transparent;
      transition: all 0.3s;

      &:focus-within {
        background: #fff;
        border-color: #ffda44;
        box-shadow: 0 0 0 2px rgba(255, 218, 68, 0.2);
      }

      input {
        border: none;
        background: transparent;
        outline: none;
        font-size: 13px;
        color: #333;
        width: 100%;
        padding: 8px 0;
      }
      i {
        color: #999;
      }
    }
  }
}

/* 订单列表 */
.order-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-item {
  background: #fff;
  border-radius: 16px;
  border: none;
  padding: 20px;
  transition: all 0.3s;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.03);

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  }

  /* 头部 */
  .item-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-bottom: 15px;
    border-bottom: 1px solid #f9f9f9;
    margin-bottom: 15px;

    .info-left {
      font-size: 13px;
      color: #999;
      .code {
        color: #333;
        font-weight: 600;
        margin-right: 15px;
      }
    }

    .status-badge {
      font-size: 13px;
      font-weight: 600;
      &.status-success {
        color: #67c23a;
      }
      &.status-warning {
        color: #e6a23c;
      }
      &.status-primary {
        color: #409eff;
      }
      &.status-danger {
        color: #ff5000;
      }
    }
  }

  /* 内容 */
  .item-body {
    display: flex;
    gap: 20px;

    .product-cover {
      width: 80px;
      height: 80px;
      border-radius: 8px;
      overflow: hidden;
      background: #f8f8f8;
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
    }

    .product-detail {
      flex: 1;
      .name {
        font-size: 16px;
        font-weight: 600;
        color: #333;
        margin-bottom: 8px;
      }
      .seller {
        font-size: 13px;
        color: #666;
        margin-bottom: 6px;
      }
      .remark {
        font-size: 12px;
        color: #999;
        background: #f9f9f9;
        padding: 4px 8px;
        border-radius: 4px;
        display: inline-block;
      }
    }

    .price-col {
      text-align: right;
      .price {
        font-size: 16px;
        font-weight: 600;
        color: #333;
      }
      .count {
        font-size: 13px;
        color: #999;
        margin: 4px 0 8px;
      }
      .total {
        font-size: 13px;
        color: #666;
        span {
          font-size: 18px;
          color: #ff5000;
          font-weight: 700;
        }
      }
    }
  }

  /* 底部 */
  .item-footer {
    margin-top: 15px;
    padding-top: 15px;
    border-top: 1px solid #f9f9f9;
    display: flex;
    justify-content: flex-end;

    .actions {
      display: flex;
      gap: 12px;
    }

    .btn {
      padding: 8px 24px;
      border-radius: 100px;
      font-size: 14px;
      font-weight: 500;
      cursor: pointer;
      border: 1px solid transparent;
      transition: all 0.3s;

      &.btn-primary {
        background: #ffda44;
        color: #333;
        border-color: #ffda44;
        &:hover {
          background: #ffcd2e;
        }
      }
      &.btn-outline {
        background: #fff;
        border-color: #ddd;
        color: #666;
        &:hover {
          border-color: #999;
          color: #333;
        }
      }
      &.btn-disabled {
        background: #f5f5f5;
        color: #bbb;
        cursor: not-allowed;
      }
    }
  }
}
</style>
