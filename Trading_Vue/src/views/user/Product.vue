<template>
  <div class="product-page-container">
    <!-- 顶部筛选与导航区域 -->
    <div class="filter-header">
      <!-- 左侧：分类标签 -->
      <div class="category-tabs">
        <div
          class="tab-item"
          v-for="(isUseCategory, index) in isUseCategoryList"
          :key="index"
          :class="{ active: isSelected(isUseCategory) }"
          @click="categorySelect(isUseCategory)"
        >
          <img
            v-if="isUseCategory.id === 0"
            class="icon-heart"
            src="@/assets/img/爱心2.png"
            alt="推荐"
          />
          <span>{{ isUseCategory.categoryName }}</span>
        </div>
      </div>

      <!-- 右侧：高级筛选工具 -->
      <div class="filter-tools">
        <div class="filter-label">
          <i class="el-icon-s-operation"></i>
          <span>筛选：</span>
        </div>
        <el-select
          v-model="productQueryDto.isBargain"
          placeholder="砍价选项"
          clearable
          @change="fetchProductList"
          class="filter-select"
          size="medium"
        >
          <template slot="prefix">
            <i class="el-icon-price-tag el-input__icon"></i>
          </template>
          <el-option label="支持砍价" :value="true"></el-option>
          <el-option label="一口价" :value="false"></el-option>
        </el-select>

        <el-date-picker
          v-model="searchTime"
          type="daterange"
          range-separator="-"
          start-placeholder="发布开始"
          end-placeholder="发布结束"
          @change="fetchProductList"
          size="medium"
          class="filter-date"
        >
        </el-date-picker>

        <el-select
          v-model="productQueryDto.categoryId"
          placeholder="全部分类"
          clearable
          @change="handleCategorySelectChange"
          class="filter-select"
          size="medium"
        >
          <template slot="prefix">
            <i class="el-icon-menu el-input__icon"></i>
          </template>
          <el-option
            v-for="item in categoryList"
            :key="item.id"
            :label="item.categoryName"
            :value="item.id"
          >
          </el-option>
        </el-select>
      </div>
    </div>

    <!-- 商品列表展示区 -->
    <div class="product-grid-section" v-loading="loading">
      <el-empty
        v-if="!loading && productList.length === 0"
        description="暂无相关商品"
        :image-size="200"
      ></el-empty>

      <!-- 使用 CSS Grid 替代 el-row 实现 4->5->6 的平滑过渡 -->
      <div class="product-list-grid" v-else>
        <div
          v-for="(product, index) in productList"
          :key="index"
          class="grid-item"
        >
          <div class="product-card" @click="route(product)">
            <!-- 封面图区域 -->
            <div class="card-cover">
              <el-image
                :src="coverListParse(product)"
                fit="cover"
                lazy
                class="cover-image"
              >
                <div slot="placeholder" class="image-slot">
                  <i class="el-icon-picture-outline"></i>
                </div>
              </el-image>
              <!-- 砍价标签 -->
              <div v-if="product.isBargain" class="tag-bargain">
                可砍价
              </div>
            </div>

            <!-- 内容区域 -->
            <div class="card-body">
              <h3 class="product-title" :title="product.productName">
                {{ product.productName }}
              </h3>

              <div class="price-row">
                <div class="price-wrapper">
                  <span class="symbol">¥</span>
                  <span class="amount">{{ product.price }}</span>
                </div>
                <span class="meta-text">{{ setShowData(product) }}</span>
                <span class="meta-text">成色: {{ product.newness }}</span>
              </div>

              <div class="user-row">
                <div class="user-info">
                  <el-avatar
                    :size="20"
                    :src="product.userAvatar"
                    icon="el-icon-user-solid"
                  ></el-avatar>
                  <span class="username">{{ product.userName }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
<script>
export default {
  name: 'Product',
  data() {
    return {
      // 商品类别列表
      categoryList: [],
      // 启用推荐的商品列表
      isUseCategoryList: [],
      // 选中的商品类别
      categorySelectedItem: {
        id: 0,
        categoryName: '猜你喜欢',
        isUse: true,
      },
      // 商品查询条件
      productQueryDto: {},
      // 商品列表
      productList: [],
      // 时间范围搜索
      searchTime: [],
      // 分页参数
      // currentPage: 1,
      // pageSize: 10,
      // 加载状态
      loading: false,
    }
  },
  created() {
    this.fetchProductList()
    this.fetchCategoryList()
  },
  methods: {
    /**
     * 设置展示数据
     * 返回"x人想要"或者"x人浏览"或者"x人收藏"中数据最大的
     */
    setShowData(product) {
      const maxNum = Math.max(product.wantNum, product.viewNum, product.starNum)
      return maxNum === product.wantNum
        ? `${maxNum}人想要`
        : maxNum === product.starNum
        ? `${maxNum}人收藏`
        : `${maxNum}人浏览`
    },
    /**
     * 路由跳转到商品详情页
     *
     * @param {Object} product 商品对象
     */
    route(product) {
      this.$router.push('/productDetail?productId=' + product.id)
    },

    /**
     * 获取商品列表
     */
    async fetchProductList() {
      this.loading = true
      // 设置查询时间范围
      let startTime = null
      let endTime = null
      if (this.searchTime != null && this.searchTime.length === 2) {
        const [startDate, endDate] = await Promise.all(
          this.searchTime.map(date => date.toISOString()),
        )
        startTime = `${startDate.split('T')[0]}T00:00:00`
        endTime = `${endDate.split('T')[0]}T23:59:59`
      }

      // 设置分页参数
      // this.productQueryDto.current = this.currentPage
      // this.productQueryDto.size = this.pageSize
      // 注意这里不用this.
      this.productQueryDto.startTime = startTime
      this.productQueryDto.endTime = endTime

      // 默认随机推荐商品
      this.productQueryDto.isRandom = true

      // 处理categoryId为0的情况，表示查询'猜你喜欢'类别
      if (this.productQueryDto.categoryId === 0) {
        this.productQueryDto.categoryId = ''
        // 如果是'猜你喜欢'类别，则设置随机推荐商品
        this.productQueryDto.isRandom = true
      }

      this.$axios
        .post('/product/query', this.productQueryDto)
        .then(res => {
          // 解构响应数据
          const { data } = res
          if (data.code === 200) {
            this.productList = data.data
            // 重置查询随机为否
            this.productQueryDto.isRandom = false
          }
        })
        .catch(error => {
          console.error('商品列表获取异常:', error)
        })
        .finally(() => {
          this.loading = false
        })
    },

    /**
     * 获取商品类别列表
     */
    fetchCategoryList() {
      this.$axios
        .post('/category/query', {})
        .then(res => {
          const { data } = res
          // console.log('完整响应:', res)
          // console.log('data数据:', data)
          // console.log('data.data:', data.data)
          if (data.code === 200) {
            this.categoryList = data.data
            // 头插法插入一个'猜你喜欢'类别
            this.categoryList.unshift({
              id: 0,
              categoryName: '猜你喜欢',
              isUse: true,
            })

            // 过滤出启用推荐的类别
            this.isUseCategoryList = this.categoryList.filter(
              category => category.isUse === true,
            )
          }
        })
        .catch(error => {
          console.error('商品类别列表获取异常:', error)
        })
    },

    /**
     * 商品类别选中事件
     *
     * @param {Object} isUseCategory 商品类别
     */
    categorySelect(isUseCategory) {
      this.categorySelectedItem = isUseCategory
      // 查询对应的分类下的商品
      this.productQueryDto.categoryId = isUseCategory.id
      this.fetchProductList()
    },

    /**
     * 处理下拉框类别选择变化
     */
    handleCategorySelectChange(selectedCategoryId) {
      // 同步更新左侧选中状态
      if (selectedCategoryId === 0 || selectedCategoryId === '') {
        // 选择"猜你喜欢"时
        this.categorySelectedItem = {
          id: 0,
          categoryName: '猜你喜欢',
          isUse: true,
        }
      } else {
        // 选择具体类别时，从categoryList中查找对应的类别对象
        const selectedCategory = this.categoryList.find(
          category => category.id === selectedCategoryId,
        )
        if (selectedCategory) {
          this.categorySelectedItem = selectedCategory
        }
      }
      this.fetchProductList()
    },

    /**
     * 判断商品类别是否被选中
     *
     * @param {Object} category 商品类别
     * @returns {boolean} 是否被选中
     */
    isSelected(isUseCategory) {
      return this.categorySelectedItem.id === isUseCategory.id
    },

    /**
     * 解析商品封面图片
     * 将逗号分隔的封面图片字符串转换为数组，并返回第一个图片URL
     *
     * @param {Object} product 商品对象
     * @returns {string} 封面图片URL
     */
    coverListParse(product) {
      if (product.coverList === null || product.coverList === undefined) {
        return ''
      }
      const coverList = product.coverList.split(',')
      return coverList[0]
    },
  },
}
</script>
<style scoped lang="scss">
.product-page-container {
  max-width: 1440px;
  margin: 0 auto;
  padding: 30px;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', Arial, sans-serif;
}

/* 顶部筛选栏 - 现代极简风格 */
.filter-header {
  background: rgba(255, 255, 255, 0.95);
  padding: 24px 32px;
  border-radius: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.03);
  margin-bottom: 32px;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 20px;
  border: none;

  .category-tabs {
    display: flex;
    gap: 12px;
    flex-wrap: wrap;

    .tab-item {
      display: flex;
      align-items: center;
      padding: 10px 24px;
      border-radius: 100px;
      background: #f7f8fa;
      color: #555;
      font-size: 16px;
      font-weight: 500;
      cursor: pointer;
      transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
      border: 1px solid transparent;

      .icon-heart {
        width: 16px;
        height: 16px;
        margin-right: 8px;
        transition: transform 0.3s;
      }

      &:hover {
        background: #fff9c4; /* 浅黄悬停 */
        color: #000;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
        transform: translateY(-1px);
      }

      &.active {
        background: #ffda44; /* 闲鱼黄 */
        color: #333;
        box-shadow: 0 4px 12px rgba(255, 218, 68, 0.4);

        .icon-heart {
          transform: scale(1.1);
          filter: none; /* 保持图标原色 */
        }
      }
    }
  }

  .filter-tools {
    display: flex;
    align-items: center;
    gap: 16px;
    width: 100%;
    padding-top: 4px;

    .filter-label {
      font-size: 14px;
      color: #888;
      font-weight: 500;
      display: flex;
      align-items: center;
      gap: 6px;
      margin-right: 8px;
    }

    .filter-select {
      width: 160px;
    }
    .filter-date {
      width: 280px;
    }

    /* Element UI 输入框深度定制 */
    ::v-deep .el-input__inner {
      border-radius: 12px;
      background-color: #f7f8fa;
      border: 1px solid transparent;
      color: #333;
      height: 42px;
      line-height: 42px;
      font-weight: 500;
      box-shadow: none;

      &:hover {
        background-color: #ffffff;
        box-shadow: 0 0 0 1px #ffda44 inset; /* 悬停边框变黄 */
      }

      &:focus {
        background-color: #ffffff;
        box-shadow: 0 0 0 2px #ffda44 inset; /* 聚焦边框变黄 */
      }
    }

    ::v-deep .el-range-editor.el-input__inner {
      padding: 0 15px;
      align-items: center;
      .el-range-input {
        background: transparent;
        color: #333;
      }
    }
  }
}

/* CSS Grid 布局：实现 4 -> 5 -> 6 的平滑缩放 */
.product-list-grid {
  display: grid;
  /* 自动填充，最小宽度260px，这样在不同屏幕下会自动计算放下4个、5个还是6个 */
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 24px;
  padding-bottom: 40px;
  min-height: 500px;
}

/* 商品卡片 - 高级质感 */
.product-card {
  background: #fff;
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.25, 0.8, 0.25, 1);
  height: 100%;
  display: flex;
  flex-direction: column;
  position: relative;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.02);

  &:hover {
    transform: translateY(-8px);
    box-shadow: 0 20px 40px rgba(0, 0, 0, 0.08);

    .cover-image {
      transform: scale(1.08);
    }
  }

  .card-cover {
    position: relative;
    width: 100%;
    padding-top: 100%;
    overflow: hidden;
    background: #f0f2f5;

    .cover-image {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      transition: transform 0.6s ease;
      object-fit: cover;
    }

    .tag-bargain {
      position: absolute;
      top: 12px;
      left: 12px;
      background: #ffda44; /* 标签改为黄色背景 */
      color: #333;
      font-size: 12px;
      font-weight: 700;
      padding: 6px 12px;
      border-radius: 100px;
      box-shadow: 0 4px 10px rgba(255, 218, 68, 0.3);
      z-index: 2;
      letter-spacing: 0.5px;
    }

    .image-slot {
      display: flex;
      justify-content: center;
      align-items: center;
      width: 100%;
      height: 100%;
      color: #e0e0e0;
      font-size: 24px;
    }
  }

  .card-body {
    padding: 16px 20px;
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 8px;

    .product-title {
      font-size: 16px;
      color: #333333; /* 标题颜色调灰 */
      line-height: 1.4;

      .newness-row {
        font-size: 14px;
        color: #666;
      }
      margin: 0;
      font-weight: 600;
      display: -webkit-box;
      -webkit-box-orient: vertical;
      -webkit-line-clamp: 2;
      overflow: hidden;
      height: 44px;
    }

    .price-row {
      display: flex;
      justify-content: space-between;
      align-items: flex-end;
      margin-top: 4px;

      .price-wrapper {
        color: #ff5000; /* 淘宝/闲鱼经典的橙红色 */
        font-weight: 700;
        letter-spacing: -0.5px;

        .symbol {
          font-size: 14px;
          margin-right: 2px;
          font-weight: 600;
        }
        .amount {
          font-size: 22px;
        }
      }

      .meta-text {
        font-size: 12px;
        color: #999;
        font-weight: 500;
      }
    }

    .user-row {
      margin-top: auto;
      padding-top: 12px;
      border-top: 1px solid #f5f5f5;

      .user-info {
        display: flex;
        align-items: center;
        gap: 10px;

        .username {
          font-size: 13px;
          color: #666;
          font-weight: 500;
          max-width: 120px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
      }
    }
  }
}
</style>
