<template>
  <div class="page-wrapper">
    <!-- 信息检索 -->
    <div class="filter-card">
      <div class="filter-row">
        <!-- 商品类别 -->
        <el-select
          clearable
          class="filter-item"
          @change="fetchFreshData"
          size="small"
          v-model="productQueryDto.categoryId"
          placeholder="商品类别"
        >
          <el-option
            v-for="item in categoryList"
            :key="item.id"
            :label="item.categoryName"
            :value="item.id"
          >
          </el-option>
        </el-select>

        <!-- 能否砍价 -->
        <el-select
          clearable
          class="filter-item"
          @change="fetchFreshData"
          size="small"
          v-model="productQueryDto.isBargain"
          placeholder="能否砍价"
        >
          <el-option label="能" :value="true"></el-option>
          <el-option label="否" :value="false"></el-option>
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

        <!-- 用户名搜索框 -->
        <el-input
          size="small"
          class="filter-item input-search"
          v-model="productQueryDto.userName"
          placeholder="用户名"
          clearable
          @clear="handleSearch()"
        >
          <!-- 搜索按钮 -->
          <el-button
            slot="append"
            @click="handleSearch()"
            icon="el-icon-search"
          ></el-button>
        </el-input>

        <!-- 商品名搜索框 -->
        <el-input
          size="small"
          class="filter-item input-search"
          v-model="productQueryDto.productName"
          placeholder="商品名"
          clearable
          @clear="handleSearch()"
        >
          <!-- 搜索按钮 -->
          <el-button
            slot="append"
            @click="handleSearch()"
            icon="el-icon-search"
          ></el-button>
        </el-input>
      </div>
    </div>

    <!-- 信息展示表格 -->
    <div class="content-card" v-loading="loading">
      <el-empty
        v-if="!loading && tableData.length === 0"
        description="暂无商品数据"
      ></el-empty>

      <div class="product-grid" v-else>
        <div class="product-card" v-for="item in tableData" :key="item.id">
          <!-- 商品封面图 -->
          <div class="card-image">
            <img
              :src="
                item.coverList
                  ? item.coverList.split(',')[0]
                  : 'https://via.placeholder.com/300x200?text=No+Image'
              "
            />
            <div class="price-tag">¥ {{ item.price }}</div>
          </div>

          <!-- 商品信息主体 -->
          <div class="card-body">
            <div class="title-row">
              <div class="product-name" :title="item.productName">
                {{ item.productName }}
              </div>
              <el-tag
                size="mini"
                effect="plain"
                type="warning"
                v-if="item.isBargain"
                >可砍价</el-tag
              >
            </div>

            <div class="meta-row">
              <el-tag size="mini" type="info">{{ item.categoryName }}</el-tag>
              <span class="inventory">库存: {{ item.inventory }}</span>
            </div>

            <div class="seller-row">
              <div class="seller-info">
                <el-avatar :size="24" :src="item.userAvatar"></el-avatar>
                <span class="seller-name">{{ item.userName }}</span>
              </div>
              <span class="time">{{ item.createTime.split(' ')[0] }}</span>
            </div>
          </div>

          <!-- 底部操作栏 -->
          <div class="card-footer">
            <el-button
              type="text"
              class="btn-icon"
              @click="handleShow(item)"
              title="查看详情"
            >
              <i class="el-icon-view"></i> 详情
            </el-button>
            <el-button
              type="text"
              class="btn-icon danger"
              @click="handleDelete(item)"
              title="删除商品"
            >
              <i class="el-icon-delete"></i> 删除
            </el-button>
          </div>
        </div>
      </div>

      <!-- 分页组件 -->
      <el-pagination
        class="pagination-container"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[10, 20]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="totalItems"
      ></el-pagination>
    </div>

    <!-- 商品详情页面 -->
    <el-drawer
      :visible.sync="drawerProductOperation"
      :with-header="false"
      :direction="direction"
      size="480px"
      custom-class="premium-drawer"
    >
      <div class="drawer-container">
        <div class="drawer-header">
          <div class="header-content">
            <div class="title">商品详情</div>
            <div class="subtitle">查看商品的详细信息及图片展示</div>
          </div>
          <div class="close-btn" @click="drawerProductOperation = false">
            <i class="el-icon-close"></i>
          </div>
        </div>

        <div class="drawer-body">
          <!-- 基本信息卡片 -->
          <div class="info-card">
            <div class="product-title">{{ data.productName }}</div>
            <div class="price-row">
              <span class="currency">¥</span>
              <span class="amount">{{ data.price }}</span>
              <el-tag
                size="mini"
                type="warning"
                v-if="data.isBargain"
                effect="plain"
                style="margin-left: 8px;"
                >可砍价</el-tag
              >
            </div>
            <div class="meta-grid">
              <div class="meta-item">
                <span class="label">分类</span>
                <span class="value">{{ data.categoryName }}</span>
              </div>
              <div class="meta-item">
                <span class="label">库存</span>
                <span class="value">{{ data.inventory }}</span>
              </div>
              <div class="meta-item">
                <span class="label">发布时间</span>
                <span class="value">{{ data.createTime }}</span>
              </div>
            </div>
          </div>

          <!-- 图片展示 -->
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

          <!-- 详细描述 -->
          <div class="section-block">
            <div class="section-title">详细描述</div>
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
      // 当前操作的数据对象
      data: {},
      // 当前页码
      currentPage: 1,
      // 页码大小
      pageSize: 10,
      // 总条数
      totalItems: 0,
      // 控制商品详情页的显示开关
      drawerProductOperation: false,
      // 控制商品图片放大弹窗显示开关
      dialogCoverExpand: false,
      // 表格数据
      tableData: [],
      // 待删除的数据数组
      deleteRows: [],
      // 商品查询条件对象
      productQueryDto: {},
      // 抽屉方向,right to left
      direction: 'rtl',
      // 封面图片
      coverList: [],
      // 放大的图片临时链接
      coverTemp: null,
      // 搜索时间范围
      searchTime: [],
      // 商品类别列表
      categoryList: [],
    }
  },
  created() {
    // 页面加载时，获取最新数据
    this.fetchFreshData()
    // 获取商品类别列表
    this.fetchCategoryList()
  },
  methods: {
    /**
     * 商品批量删除操作
     */
    async batchDelete() {
      if (!this.deleteRows.length) {
        this.$message(`未选中任何数据`)
        return
      }
      const confirmed = await this.$swalConfirm({
        title: '删除商品数据',
        text: `删除后不可恢复，是否继续？`,
        icon: 'warning',
      })
      if (confirmed) {
        try {
          console.log('deleteRows[0]:', this.deleteRows[0])
          let ids = this.deleteRows
          console.log('ids:', ids)
          const response = await this.$axios.post(`/product/batchDelete`, ids)
          if (response.data.code === 200) {
            this.$notify({
              duration: 1000,
              title: '信息删除',
              message: '删除成功',
              type: 'success',
            })
            this.deleteRows = []
            this.fetchFreshData()
            return
          }
        } catch (error) {
          this.$message.error('商品信息删除异常：', error)
          console.error(`商品信息删除异常：`, error)
        }
      }
    },

    /**
     * 商品查询操作
     * 获取最新数据并刷新页面
     */
    async fetchFreshData() {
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

      // 设置分页参数
      this.productQueryDto.current = this.currentPage
      this.productQueryDto.size = this.pageSize
      // 注意这里不用this.
      this.productQueryDto.startTime = startTime
      this.productQueryDto.endTime = endTime

      // 发送请求
      this.$axios
        .post('/product/query', this.productQueryDto)
        .then(res => {
          const { data } = res
          // console.log(data)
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
     * 获取商品类别列表
     */
    fetchCategoryList() {
      this.$axios
        .post('/category/query', {})
        .then(res => {
          const { data } = res
          console.log(data)
          if (data.code === 200) {
            this.categoryList = data.data
          }
        })
        .catch(error => {
          console.error('商品类别列表获取异常:', error)
        })
    },

    /**
     * 搜索按钮点击事件
     * 重置页码为1，然后调用fetchFreshData刷新页面
     */
    handleSearch() {
      // 重置页码
      this.currentPage = 1
      // console.log('tableData:', this.tableData)
      // 调用刷新页面方法
      this.fetchFreshData()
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
      this.deleteRows = [row.id]
      // 执行删除
      this.batchDelete()
    },

    /**
     * 商品详情点击事件
     * 打开商品详情页面并赋值当前操作数据对象
     */
    handleShow(row) {
      // 赋值当前操作数据对象
      //注意这里使用了浅拷贝,创建当前行数据的独立副本
      //用于商品详情页面的操作,避免直接修改原始表格数据
      this.data = { ...row }
      // 打开商品详情对话框
      this.drawerProductOperation = true
      // 解析商品封面图片,传入当前行的coverList属性
      this.parseCoverList(row.coverList)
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
    width: 160px;
    flex-shrink: 0;
    &.date-picker {
      width: 260px;
    }
    &.input-search {
      width: 200px;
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
    box-shadow: 0 0 0 2px #ffda44 inset; /* 聚焦金黄色 */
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

/* 商品网格布局 */
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 24px;
}

.product-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid #f0f2f5;
  transition: all 0.3s;
  display: flex;
  flex-direction: column;
  min-height: 300px;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 12px 32px rgba(0, 0, 0, 0.08);
    border-color: #e4e7ed;
  }

  .card-image {
    position: relative;
    height: 150px;
    background: #f5f7fa;
    overflow: hidden;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      transition: transform 0.5s;
    }

    &:hover img {
      transform: scale(1.05);
    }

    .price-tag {
      position: absolute;
      bottom: 10px;
      left: 10px;
      background: rgba(255, 255, 255, 0.9);
      padding: 4px 12px;
      border-radius: 20px;
      color: #ff4d4f;
      font-weight: 700;
      font-size: 16px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }
  }

  .card-body {
    padding: 12px;
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 6px;

    .title-row {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      gap: 8px;

      .product-name {
        font-size: 14px;
        font-weight: 600;
        color: #333;
        line-height: 1.4;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
    }

    .meta-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-size: 12px;
      color: #909399;
    }

    .seller-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: auto;
      padding-top: 8px;
      border-top: 1px dashed #f0f0f0;

      .seller-info {
        display: flex;
        align-items: center;
        gap: 6px;
        .seller-name {
          font-size: 12px;
          color: #606266;
          max-width: 80px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
      }

      .time {
        font-size: 12px;
        color: #999;
      }
    }
  }

  .card-footer {
    padding: 8px 12px;
    background: #f9fafc;
    display: flex;
    justify-content: space-between;
    border-top: 1px solid #f0f0f0;

    .btn-icon {
      font-size: 14px;
      padding: 4px 8px;
      border-radius: 6px;
      color: #606266;
      display: flex;
      align-items: center;
      gap: 4px;
      transition: all 0.3s;

      &:hover {
        background: #fff;
        color: #ffda44;
      }

      &.danger:hover {
        color: #ff4d4f;
      }
    }
  }
}

.pagination-container {
  margin-top: 24px;
  text-align: right;
  padding-right: 10px;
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

  .product-title {
    font-size: 18px;
    font-weight: 600;
    color: #333;
    margin-bottom: 12px;
    line-height: 1.4;
  }

  .price-row {
    display: flex;
    align-items: baseline;
    margin-bottom: 20px;

    .currency {
      font-size: 16px;
      color: #ff4d4f;
      font-weight: 600;
      margin-right: 2px;
    }

    .amount {
      font-size: 28px;
      color: #ff4d4f;
      font-weight: 700;
      font-family: 'DIN Alternate', sans-serif;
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
