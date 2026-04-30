<template>
  <div class="page-wrapper">
    <div class="section-header">
      <div class="title">我的发布</div>
      <div class="subtitle">管理您发布的闲置宝贝</div>
    </div>

    <!-- 商品列表 -->
    <div class="product-list-container" v-loading="loading">
      <el-empty
        v-if="!loading && productList.length === 0"
        description="暂无发布的商品"
        :image-size="200"
      ></el-empty>

      <div class="product-grid" v-else>
        <div
          v-for="(product, index) in productList"
          :key="index"
          class="grid-item"
          @click="route(product)"
        >
          <div class="product-card">
            <!-- 封面图 -->
            <div class="card-cover">
              <img :src="coverListParse(product)" class="cover-image" alt="" />
              <div class="tag-bargain" v-if="product.isBargain">可小刀</div>
            </div>

            <!-- 内容区 -->
            <div class="card-body">
              <h3 class="product-title">{{ product.productName }}</h3>

              <div class="price-row">
                <div class="price-wrapper">
                  <span class="symbol">¥</span>
                  <span class="amount">{{ product.price }}</span>
                </div>
                <span class="stat-text">{{ setShowData(product) }}</span>
              </div>

              <!-- 操作按钮 -->
              <div class="action-row">
                <button class="btn btn-edit" @click.stop="handleEdit(product)">
                  编辑
                </button>
                <button
                  class="btn btn-delete"
                  @click.stop="handleDelete(product)"
                >
                  删除
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
<script>
import { setProductInfo } from '@/utils/storage'
export default {
  name: 'MyProduct',
  data() {
    return {
      productList: [], // 商品列表
      loading: false,
    }
  },
  created() {
    this.fetchProductList()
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
        : maxNum === product.viewNum
        ? `${maxNum}人浏览`
        : `${maxNum}人收藏`
    },
    /**
     * 获取商品列表
     */
    fetchProductList() {
      this.loading = true
      this.$axios
        .post('/product/queryByUser', {})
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
    /**
     * 路由跳转到商品详情页
     *
     * @param {Object} product 商品对象
     */
    route(product) {
      this.$router.push('/productDetail?productId=' + product.id)
    },
    /**
     * 删除商品
     *
     * @param {Object} product 待处理商品对象
     */
    async handleDelete(product) {
      console.log('删除商品:', product)
      // 弹窗确认删除
      const confirmed = await this.$swalConfirm({
        title: `删除【${product.productName}】商品`,
        text: `删除后不可恢复，是否继续？`,
        icon: 'warning',
      })
      if (confirmed) {
        try {
          let ids = [product.id]
          const response = await this.$axios.post(`/product/batchDelete`, ids)
          if (response.data.code === 200) {
            this.$notify({
              duration: 1500,
              title: '信息删除',
              message: '删除成功',
              type: 'success',
            })
            this.fetchProductList()
            return
          }
        } catch (error) {
          this.$notify({
            duration: 1500,
            title: '信息删除',
            message: '删除失败',
            type: 'error',
          })
          // console.error(`商品信息删除异常：`, error)
        }
      }
    },
    /**
     * 编辑商品
     *
     * @param {Object} product 待处理商品对象
     */
    handleEdit(product) {
      // 先将需要编辑的商品信息存储到sessionStorage
      setProductInfo(product)
      this.$router.push('/editProduct')
    },
  },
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
  border: none;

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
    background: #f8f8f8;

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
  }

  .card-body {
    padding: 16px 20px;
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 12px;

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

      .price-wrapper {
        color: #ff5000;
        font-weight: 700;
        line-height: 1;

        .symbol {
          font-size: 14px;
          margin-right: 2px;
        }
        .amount {
          font-size: 22px;
        }
      }

      .stat-text {
        font-size: 12px;
        color: #999;
      }
    }

    .action-row {
      margin-top: auto;
      padding-top: 15px;
      border-top: 1px solid #f5f5f5;
      display: flex;
      gap: 10px;

      .btn {
        flex: 1;
        border: none;
        padding: 8px 0;
        border-radius: 8px;
        font-size: 14px;
        font-weight: 500;
        cursor: pointer;
        transition: all 0.2s;

        &.btn-edit {
          background: #fff9c4;
          color: #333;
          &:hover {
            background: #ffda44;
          }
        }

        &.btn-delete {
          background: #f5f5f5;
          color: #999;
          &:hover {
            background: #ffebee;
            color: #ff4d4f;
          }
        }
      }
    }
  }
}
</style>
