<template>
  <div class="page-wrapper">
    <!-- 搜索头部信息 -->
    <div class="search-header">
      <div class="header-content">
        <div class="search-info">
          <span class="label">搜索结果：</span>
          <span class="keyword">"{{ searchKey }}"</span>
          <span class="count">共找到 {{ productList.length }} 件宝贝</span>
        </div>
      </div>
    </div>

    <!-- 商品列表 -->
    <div class="product-list-container" v-loading="loading">
      <el-empty
        v-if="!loading && productList.length === 0"
        description="暂无相关商品，换个词试试吧"
        :image-size="200"
      ></el-empty>

      <div class="product-grid" v-else>
        <div
          v-for="(product, index) in productList"
          :key="index"
          class="grid-item"
        >
          <div class="product-card" @click="route(product)">
            <!-- 封面图 -->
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
              <div class="tag-bargain" v-if="product.isBargain">可小刀</div>
            </div>

            <!-- 内容区 -->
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
import { getSearchKey } from '@/utils/storage'
export default {
  data() {
    return {
      searchKey: '',
      keyInterval: null, // 用于存储定时器的引用
      productQueryDto: {}, // 商品查询参数
      productList: [], // 商品列表
      loading: false,
    }
  },
  created() {
    this.startKeyLoader() // 启动定时器
  },
  beforeDestroy() {
    this.clearKeyLoader() // 清除定时器
  },
  methods: {
    /**
     * 路由跳转到商品详情页
     *
     * @param {Object} product 商品对象
     */
    route(product) {
      this.$router.push('/productDetail?productId=' + product.id)
    },
    loadKey() {
      const key = getSearchKey()
      if (key !== this.searchKey) {
        // 如果搜索关键词发生变化，则重新获取商品列表
        this.searchKey = key
        this.fetchProductList()
      }
    },
    startKeyLoader() {
      // 每隔一定时间调用 loadKey 方法
      this.keyInterval = setInterval(() => {
        this.loadKey()
      }, 1000) // 每1000毫秒（1秒）调用一次
    },
    clearKeyLoader() {
      // 清除定时器
      if (this.keyInterval) {
        clearInterval(this.keyInterval)
        this.keyInterval = null // 重置定时器引用
      }
    },
    fetchProductList() {
      this.loading = true
      // 设置查询参数
      this.productQueryDto.productName = this.searchKey
      // console.log('搜索关键词:', this.searchKey)
      // 设置分页参数
      // this.productQueryDto.current = this.currentPage
      // this.productQueryDto.size = this.pageSize

      this.$axios
        .post('/product/query', this.productQueryDto)
        .then(res => {
          // 解构响应数据
          const { data } = res
          if (data.code === 200) {
            // console.log('商品列表:', data.data)
            this.productList = data.data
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
     * 设置展示数据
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
.page-wrapper {
  max-width: 1440px;
  margin: 0 auto;
  padding: 30px;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', Arial, sans-serif;
}

.search-header {
  background: #fff;
  padding: 24px 32px;
  border-radius: 20px;
  margin-bottom: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);

  .search-info {
    font-size: 18px;
    color: #333;

    .label {
      color: #666;
    }
    .keyword {
      color: #ff5000;
      font-weight: 700;
      margin: 0 8px;
      font-size: 20px;
    }
    .count {
      font-size: 14px;
      color: #999;
      margin-left: 12px;
    }
  }
}

/* Grid 布局 */
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 24px;
  padding-bottom: 40px;
}

/* 商品卡片 */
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
      background: #ffda44;
      color: #333;
      font-size: 12px;
      font-weight: 700;
      padding: 6px 12px;
      border-radius: 100px;
      box-shadow: 0 4px 10px rgba(255, 218, 68, 0.3);
      z-index: 2;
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
      color: #333;
      line-height: 1.4;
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
        color: #ff5000;
        font-weight: 700;
        line-height: 1;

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
