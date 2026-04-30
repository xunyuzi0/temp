<template>
  <div class="page-wrapper">
    <!-- 信息搜索 -->
    <div class="filter-card">
      <div class="filter-row">
        <!-- 订单状态 -->
        <el-select
          clearable
          class="filter-item"
          @change="fetchFreshData"
          size="small"
          v-model="selectedStatus"
          placeholder="订单状态"
        >
          <el-option label="未付款" :value="1"></el-option>
          <el-option label="已付款" :value="2"></el-option>
          <el-option label="退款待审核" :value="3"></el-option>
          <el-option label="退款已通过" :value="4"></el-option>
        </el-select>

        <!-- 时间范围搜索 -->
        <el-date-picker
          class="filter-item date-picker"
          @change="fetchFreshData"
          size="small"
          v-model="searchTime"
          type="daterange"
          range-separator="至"
          start-placeholder="发布开始"
          end-placeholder="发布结束"
        >
        </el-date-picker>

        <!-- 商品名搜索框 -->
        <el-input
          size="small"
          class="filter-item input-search"
          v-model="ordersQueryDto.productName"
          placeholder="商品名"
          clearable
          @clear="handleFilterClear"
        >
          <!-- 搜索按钮 -->
          <el-button
            slot="append"
            @click="handleFilter()"
            icon="el-icon-search"
          ></el-button>
        </el-input>

        <!-- 订单号搜索框 -->
        <el-input
          size="small"
          class="filter-item input-search"
          v-model="ordersQueryDto.code"
          placeholder="订单号"
          clearable
          @clear="handleFilterClear"
        >
          <!-- 搜索按钮 -->
          <el-button
            slot="append"
            @click="handleFilter()"
            icon="el-icon-search"
          ></el-button>
        </el-input>
      </div>
    </div>

    <!-- 信息展示表格 -->
    <div class="content-card" v-loading="loading">
      <el-table
        :data="tableData"
        style="width: 100%"
        :header-cell-style="{
          background: '#f5f7fa',
          color: '#606266',
          fontWeight: '600',
        }"
      >
        <!-- 序号 -->
        <el-table-column type="index" width="80" label="序号" align="center">
        </el-table-column>

        <!-- 订单号 -->
        <el-table-column
          prop="code"
          width="250"
          label="订单号"
        ></el-table-column>

        <!-- 商品名 -->
        <el-table-column prop="productName" label="商品名"></el-table-column>

        <!-- 购买数量 -->
        <el-table-column
          prop="buyNumber"
          width="100"
          label="购买数量"
          align="center"
        ></el-table-column>

        <!-- 购买价格 -->
        <el-table-column
          prop="buyPrice"
          width="120"
          label="购买价格"
          align="center"
        ></el-table-column>

        <!-- 订单状态 -->
        <el-table-column width="140" label="订单状态" align="center">
          <template slot-scope="scope">
            <el-tag
              size="small"
              :type="getOrderStatusType(scope.row)"
              effect="plain"
            >
              {{ getOrderStatus(scope.row) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 买家用户头像 -->
        <el-table-column
          prop="sellUserAvatar"
          width="80"
          label="头像"
          align="center"
        >
          <template slot-scope="scope">
            <el-avatar
              :size="36"
              :src="scope.row.sellUserAvatar"
              style="vertical-align: middle;"
            ></el-avatar>
          </template>
        </el-table-column>

        <!-- 买家用户名 -->
        <el-table-column
          prop="sellUserName"
          width="120"
          label="买家"
        ></el-table-column>

        <!-- 卖家用户头像 -->
        <el-table-column
          prop="buyUserAvatar"
          width="80"
          label="头像"
          align="center"
        >
          <template slot-scope="scope">
            <el-avatar
              :size="36"
              :src="scope.row.buyUserAvatar"
              style="vertical-align: middle;"
            ></el-avatar>
          </template>
        </el-table-column>

        <!-- 卖家用户名 -->
        <el-table-column
          prop="buyUserName"
          width="120"
          label="卖家"
        ></el-table-column>

        <!-- 订单创建时间 -->
        <el-table-column
          prop="createTime"
          width="200"
          label="订单创建时间"
        ></el-table-column>

        <!-- 操作栏 -->
        <el-table-column width="120" label="操作" align="center" fixed="right">
          <template slot-scope="scope">
            <el-button
              type="text"
              class="btn-icon"
              @click="handleShow(scope.row)"
              title="详情"
            >
              <i class="el-icon-document"></i>
            </el-button>
            <el-button
              type="text"
              class="btn-icon danger"
              @click="handleDelete(scope.row)"
              title="删除"
            >
              <i class="el-icon-delete"></i>
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <div class="pagination-container">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[10, 20, 50]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalItems"
        ></el-pagination>
      </div>
    </div>

    <!-- 商品详情页面 -->
    <el-drawer
      :visible.sync="drawerOrdersOperation"
      :with-header="false"
      :direction="direction"
      size="480px"
      custom-class="premium-drawer"
    >
      <div class="drawer-container">
        <div class="drawer-header">
          <div class="header-content">
            <div class="title">订单详情</div>
            <div class="subtitle">订单号：{{ data.code }}</div>
          </div>
          <div class="close-btn" @click="drawerOrdersOperation = false">
            <i class="el-icon-close"></i>
          </div>
        </div>

        <div class="drawer-body">
          <!-- 订单状态卡片 -->
          <div class="info-card">
            <div class="card-title">订单状态</div>
            <div class="status-steps">
              <div class="step-item" :class="{ active: data.tradeStatus }">
                <div class="icon"><i class="el-icon-bank-card"></i></div>
                <div class="text">
                  <div class="label">支付状态</div>
                  <div class="value">
                    {{ data.tradeStatus ? '已付款' : '未付款' }}
                  </div>
                  <div class="time" v-if="data.tradeStatus">
                    {{ data.tradeTime }}
                  </div>
                </div>
              </div>
              <div class="step-item" :class="{ active: data.refundStatus }">
                <div class="icon"><i class="el-icon-refresh-left"></i></div>
                <div class="text">
                  <div class="label">退款申请</div>
                  <div class="value">
                    {{ data.refundStatus ? '已申请' : '未申请' }}
                  </div>
                  <div class="time" v-if="data.refundStatus">
                    {{ data.refundTime }}
                  </div>
                </div>
              </div>
              <div class="step-item" :class="{ active: data.refundConfirm }">
                <div class="icon"><i class="el-icon-circle-check"></i></div>
                <div class="text">
                  <div class="label">退款审核</div>
                  <div class="value">
                    {{ data.refundConfirm ? '已通过' : '未审核' }}
                  </div>
                  <div class="time" v-if="data.refundConfirm">
                    {{ data.refundConfirmTime }}
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 交易信息 -->
          <div class="info-card">
            <div class="card-title">交易信息</div>
            <div class="meta-grid">
              <div class="meta-item">
                <span class="label">商品名称</span>
                <span class="value">{{ data.productName }}</span>
              </div>
              <div class="meta-item">
                <span class="label">购买数量</span>
                <span class="value">{{ data.buyNumber }}</span>
              </div>
              <div class="meta-item">
                <span class="label">单价</span>
                <span class="value">¥ {{ data.buyPrice }}</span>
              </div>
              <div class="meta-item">
                <span class="label">总金额</span>
                <span class="value highlight"
                  >¥ {{ (data.buyPrice * data.buyNumber).toFixed(2) }}</span
                >
              </div>
            </div>
          </div>

          <!-- 商品图册 -->
          <div class="section-block">
            <div class="section-title">商品图册</div>
            <div class="image-grid">
              <div
                class="image-item"
                v-for="(imgUrl, index) in coverList"
                :key="index"
                @click="coverExpand(imgUrl)"
              >
                <img :src="imgUrl" />
                <div class="hover-overlay">
                  <i class="el-icon-zoom-in"></i>
                </div>
              </div>
            </div>
          </div>

          <!-- 商品详情 -->
          <div class="section-block">
            <div class="section-title">商品详情</div>
            <div
              class="detail-content"
              v-html="data.detail || '暂无描述'"
            ></div>
          </div>
        </div>
      </div>
    </el-drawer>

    <!-- 商品图片放大弹窗 -->
    <el-dialog
      :visible.sync="dialogCoverExpand"
      width="600px"
      :show-close="false"
      custom-class="image-preview-dialog"
      append-to-body
    >
      <div class="preview-wrapper">
        <img :src="coverTemp" class="preview-img" />
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      loading: false,
      // 当前操作的数据对象（新增或编辑）
      data: {},
      // 当前页码
      currentPage: 1,
      // 页码大小
      pageSize: 10,
      // 总条数
      totalItems: 0,
      // 表格数据
      tableData: [],
      // 待删除的数据行
      deleteRows: [],
      // 商品查询条件对象
      ordersQueryDto: {},
      // 商品详情页面
      drawerOrdersOperation: false,
      // 放大的图片临时链接
      coverTemp: null,
      // 控制图片放大弹窗显示
      dialogCoverExpand: false,
      // 存储封面图片列表
      coverList: [],
      // 抽屉方向
      direction: 'rtl',
      // 选中的订单状态
      selectedStatus: null,
      // 订单搜索时间
      searchTime: [],
    }
  },
  created() {
    // 页面加载时，获取数据
    this.fetchFreshData()
  },
  methods: {
    /**
     * 批量删除数据
     */
    async batchDelete() {
      if (!this.deleteRows.length) {
        this.$message(`未选中任何数据`)
        return
      }
      const confirmed = await this.$swalConfirm({
        title: '删除订单数据',
        text: `删除后不可恢复，是否继续？`,
        icon: 'warning',
      })
      if (confirmed) {
        try {
          let ids = this.deleteRows.map(entity => entity.id)
          const response = await this.$axios.post(`/orders/batchDelete`, ids)
          if (response.data.code === 200) {
            this.$notify({
              duration: 1000,
              title: '信息删除',
              message: '删除成功',
              type: 'success',
            })
            this.fetchFreshData()
            return
          }
        } catch (error) {
          this.$message.error('订单信息删除异常：', error)
          console.error(`订单信息删除异常：`, error)
        }
      }
    },
    /**
     * 订单查询操作
     */
    fetchFreshData() {
      this.loading = true
      // 清空之前的查询结果
      this.tableData = []
      // 设置查询时间范围
      let startTime = null
      let endTime = null
      if (this.searchTime && this.searchTime.length === 2) {
        // 处理日期
        const startDate = this.searchTime[0]
        const endDate = this.searchTime[1]
        // 格式化日期
        startTime = this.formatDate(startDate, 'start')
        endTime = this.formatDate(endDate, 'end')
      }
      this.ordersQueryDto.current = this.currentPage
      this.ordersQueryDto.size = this.pageSize
      this.ordersQueryDto.startTime = startTime
      this.ordersQueryDto.endTime = endTime

      // 清除之前的状态查询条件
      delete this.ordersQueryDto.tradeStatus
      delete this.ordersQueryDto.refundStatus
      delete this.ordersQueryDto.refundConfirm

      // 根据选中的状态设置相应的查询条件
      if (this.selectedStatus) {
        switch (this.selectedStatus) {
          case 1: // 未付款
            this.ordersQueryDto.tradeStatus = false
            break
          case 2: // 已付款
            this.ordersQueryDto.tradeStatus = true
            this.ordersQueryDto.refundStatus = false
            break
          case 3: // 退款待审核
            this.ordersQueryDto.tradeStatus = true
            this.ordersQueryDto.refundStatus = true
            this.ordersQueryDto.refundConfirm = false
            break
          case 4: // 退款已通过
            this.ordersQueryDto.tradeStatus = true
            this.ordersQueryDto.refundStatus = true
            this.ordersQueryDto.refundConfirm = true
            break
        }
      }

      // 发送请求
      this.$axios
        .post('/orders/query', this.ordersQueryDto)
        .then(res => {
          const { data } = res
          if (data.code === 200) {
            this.tableData = data.data
            this.totalItems = data.total
          }
        })
        .catch(error => {
          this.$notify.error({
            title: '查询操作',
            message: error,
          })
        })
        .finally(() => {
          this.loading = false
        })
    },
    /**
     * 日期格式化方法
     */
    formatDate(date, type = 'start') {
      // 为空则返回null
      if (!date) return null

      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')

      if (type === 'start') {
        return `${year}-${month}-${day}T00:00:00`
      } else {
        return `${year}-${month}-${day}T23:59:59`
      }
    },
    /**
     * 信息搜索并刷新页面
     */
    handleFilter() {
      // 重置页码
      this.currentPage = 1
      this.fetchFreshData()
    },
    /**
     * 清空搜索框内容
     */
    handleFilterClear() {
      this.handleFilter()
    },
    /**
     * 页码大小改变事件
     *
     * @param {Number} val 页码大小
     */
    handleSizeChange(val) {
      this.pageSize = val
      this.currentPage = 1
      this.fetchFreshData()
    },
    /**
     * 页码改变事件
     *
     * @param {Number} val 页码
     */
    handleCurrentChange(val) {
      this.currentPage = val
      this.fetchFreshData()
    },
    /**
     * 行数据删除操作
     *
     * @param {Object} row 被删除的行数据
     */
    handleDelete(row) {
      // 添加到待删除数组
      this.deleteRows.push(row)
      // 执行删除
      this.batchDelete()
    },
    /**
     * 订单详情点击事件
     * 打开订单详情页面并赋值当前操作数据对象
     */
    handleShow(row) {
      // 赋值当前操作数据对象
      //注意这里使用了浅拷贝,创建当前行数据的独立副本
      //用于页面的操作,避免直接修改原始表格数据
      this.data = { ...row }
      // 打开商品详情对话框
      this.drawerOrdersOperation = true
      // 解析商品封面图片,传入当前行的coverList属性
      this.parseCoverList(row.productCover)
    },
    /**
     * 商品封面图片解析
     *
     * @param {String} coverListString 商品封面图片字符串,这是在data中定义的coverList属性
     */
    parseCoverList(coverListString) {
      // 使用spilt(',')方法以','分隔,解析封面图片字符串
      this.coverList = coverListString.split(',')
    },
    /**
     * 商品封面图片点击事件
     * 放大查看图片
     *
     * @param {*} imgUrl 图片链接
     */
    coverExpand(imgUrl) {
      // 赋值临时链接
      this.coverTemp = imgUrl
      // 打开弹窗
      this.dialogCoverExpand = true
    },
    /**
     * 设置订单状态
     */
    getOrderStatus(row) {
      // 根据业务逻辑判断订单状态
      const { tradeStatus, refundStatus, refundConfirm } = row
      if (!tradeStatus) {
        return '未付款'
      } else if (tradeStatus && !refundStatus) {
        return '已付款'
      } else if (refundStatus && !refundConfirm) {
        return '退款待审核'
      } else {
        return '退款已通过'
      }
    },
    /**
     * 获取订单状态类型
     */
    getOrderStatusType(row) {
      const { tradeStatus, refundStatus, refundConfirm } = row
      if (!tradeStatus) {
        return 'info'
      } else if (tradeStatus && !refundStatus) {
        return 'success'
      } else if (refundStatus && !refundConfirm) {
        return 'warning'
      } else {
        return 'danger'
      }
    },
  },
}
</script>
<style scoped lang="scss">
/* 页面容器 */
.page-wrapper {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 卡片通用样式 */
.filter-card,
.content-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.03);
}

/* 筛选区样式 */
.filter-card {
  .filter-row {
    display: flex;
    flex-wrap: nowrap;
    gap: 12px;
    align-items: center;
    overflow-x: auto;
    padding-bottom: 4px;
  }

  .filter-item {
    width: 200px;
    &.date-picker {
      width: 280px;
    }
    &.input-search {
      width: 240px;
    }
  }
}

/* 深度定制 Element UI 样式 */
::v-deep .el-input__inner {
  background-color: #f7f8fa;
  border: 1px solid transparent;
  border-radius: 8px;
  height: 36px;
  line-height: 36px;
  transition: all 0.3s;

  &:hover {
    background-color: #fff;
    box-shadow: 0 0 0 1px #e0e0e0 inset;
  }
  &:focus {
    background-color: #fff;
    box-shadow: 0 0 0 2px #ffda44 inset;
  }
}

/* 搜索按钮样式统一为黄色 */
::v-deep .el-input-group__append {
  background-color: #ffda44;
  border-color: #ffda44;
  color: #333;
  font-weight: bold;
  border-top-right-radius: 8px;
  border-bottom-right-radius: 8px;
  &:hover {
    background-color: #ffcd2e;
    border-color: #ffcd2e;
  }
}

::v-deep .el-table {
  th {
    background-color: #f9fafb;
    color: #333;
    font-weight: 600;
    border-bottom: 1px solid #f0f0f0;
  }
  td {
    padding: 12px 0 !important;
  }
}

.pagination-container {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}

/* 按钮样式 */
.btn-icon {
  font-size: 16px;
  padding: 8px;
  border-radius: 8px;
  transition: all 0.3s;
  color: #606266;

  &:hover {
    color: #ffda44;
    background: #fff9c4;
  }

  &.danger {
    &:hover {
      color: #ff4d4f;
      background: #fff1f0;
    }
  }
}

/* Premium Drawer Styles */
::v-deep .premium-drawer {
  outline: none;

  .el-drawer__body {
    height: 100%;
    padding: 0;
  }
}

.drawer-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #f7f8fa;

  .drawer-header {
    background: #fff;
    padding: 24px;
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    border-bottom: 1px solid #f0f0f0;
    flex-shrink: 0;

    .title {
      font-size: 20px;
      font-weight: 700;
      color: #1a1a1a;
      margin-bottom: 4px;
    }

    .subtitle {
      font-size: 13px;
      color: #909399;
    }

    .close-btn {
      cursor: pointer;
      padding: 8px;
      border-radius: 50%;
      transition: all 0.3s;
      color: #909399;

      &:hover {
        background: #f5f7fa;
        color: #333;
      }

      i {
        font-size: 20px;
      }
    }
  }

  .drawer-body {
    flex: 1;
    overflow-y: auto;
    padding: 24px;
    display: flex;
    flex-direction: column;
    gap: 24px;
  }
}

.info-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.02);

  .card-title {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin-bottom: 16px;
  }

  .status-steps {
    display: flex;
    flex-direction: column;
    gap: 16px;

    .step-item {
      display: flex;
      gap: 12px;
      opacity: 0.5;
      transition: all 0.3s;

      &.active {
        opacity: 1;
        .icon {
          background: #e6f7ff;
          color: #1890ff;
        }
      }

      .icon {
        width: 36px;
        height: 36px;
        border-radius: 50%;
        background: #f5f5f5;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #999;
        font-size: 18px;
      }

      .text {
        display: flex;
        flex-direction: column;
        gap: 2px;
        .label {
          font-size: 13px;
          color: #666;
        }
        .value {
          font-size: 14px;
          font-weight: 600;
          color: #333;
        }
        .time {
          font-size: 12px;
          color: #999;
        }
      }
    }
  }

  .meta-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
    background: #f9fafc;
    padding: 16px;
    border-radius: 12px;

    .meta-item {
      display: flex;
      flex-direction: column;
      gap: 4px;

      .label {
        font-size: 12px;
        color: #909399;
      }
      .value {
        font-size: 14px;
        color: #333;
        font-weight: 500;
      }
      .highlight {
        color: #ff4d4f;
        font-weight: 700;
        font-size: 16px;
      }
    }
  }
}

.section-block {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.02);

  .section-title {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin-bottom: 16px;
    padding-left: 10px;
    border-left: 4px solid #ffda44;
    line-height: 1;
  }
}

.image-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;

  .image-item {
    aspect-ratio: 1;
    border-radius: 8px;
    overflow: hidden;
    position: relative;
    cursor: pointer;
    border: 1px solid #f0f0f0;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      transition: transform 0.3s;
    }

    .hover-overlay {
      position: absolute;
      inset: 0;
      background: rgba(0, 0, 0, 0.3);
      display: flex;
      align-items: center;
      justify-content: center;
      opacity: 0;
      transition: opacity 0.3s;
      color: #fff;
      font-size: 24px;
    }

    &:hover {
      img {
        transform: scale(1.05);
      }
      .hover-overlay {
        opacity: 1;
      }
    }
  }
}

.detail-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;

  ::v-deep img {
    max-width: 100%;
    border-radius: 8px;
    margin: 10px 0;
  }
}

/* 图片预览弹窗样式 */
::v-deep .image-preview-dialog {
  border-radius: 12px;
  background: transparent; /* 背景透明，去除默认白边 */
  box-shadow: none; /* 去除默认阴影 */

  .el-dialog__header {
    display: none; /* 隐藏头部，消除顶部多余空间 */
  }

  .el-dialog__body {
    padding: 0; /* 清除内边距 */
    background: transparent;
    display: flex;
    justify-content: center;
  }
}

.preview-wrapper {
  width: 100%;
}

.preview-img {
  width: 100%;
  max-height: 80vh; /* 限制最大高度，防止溢出屏幕 */
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2); /* 给图片添加独立的阴影 */
  object-fit: contain;
  background: #fff; /* 防止透明图片背景问题 */
}
</style>
