<template>
  <div class="page-wrapper">
    <div class="main-container">
      <!-- 左侧：图片展示区 -->
      <div class="gallery-section">
        <!-- 大图展示 -->
        <div class="main-image-box">
          <div class="nav-btn prev" @click="coverToLeft">
            <i class="el-icon-arrow-left"></i>
          </div>
          <img :src="coverItem" class="main-img" alt="商品主图" />
          <div class="nav-btn next" @click="coverToRight">
            <i class="el-icon-arrow-right"></i>
          </div>
        </div>
        <!-- 缩略图列表 -->
        <div class="thumbnail-list">
          <div
            v-for="(item, index) in productCoverList"
            :key="index"
            class="thumb-item"
            :class="{ active: coverIndex === index }"
            @click="coverSelect(item, index)"
          >
            <img :src="item" alt="缩略图" />
          </div>
        </div>
      </div>

      <!-- 右侧：信息与操作区 -->
      <div class="info-section">
        <h1 class="product-title">{{ product.productName }}</h1>

        <!-- 价格与标签 -->
        <div class="price-row">
          <div class="price-wrapper">
            <span class="symbol">¥</span>
            <span class="amount">{{ product.price }}</span>
          </div>
          <div class="tags-wrapper">
            <span class="tag-badge bargain" v-if="product.isBargain"
              >可小刀</span
            >
            <span class="tag-badge fixed" v-else>一口价</span>
            <span class="tag-badge stock">库存 {{ product.inventory }}</span>
          </div>
        </div>

        <!-- 数据统计 -->
        <div class="stats-row">
          <div class="stat-item">
            <span class="num">{{ product.viewNum }}</span>
            <span class="label">浏览</span>
          </div>
          <div class="divider"></div>
          <div class="stat-item">
            <span class="num">{{ product.wantNum }}</span>
            <span class="label">想要</span>
          </div>
          <div class="divider"></div>
          <div class="stat-item">
            <span class="num">{{ product.starNum }}</span>
            <span class="label">收藏</span>
          </div>
          <div class="divider"></div>
          <div class="stat-item">
            <span class="num">{{ product.newness }}</span>
            <span class="label">新旧程度</span>
          </div>
        </div>

        <!-- 卖家信息 -->
        <div class="seller-card">
          <el-avatar :size="40" :src="product.userAvatar"></el-avatar>
          <div class="seller-info">
            <div class="name">{{ product.userName }}</div>
            <div class="sub">发布于 {{ product.categoryName }}</div>
          </div>
        </div>

        <!-- 商品描述 -->
        <div class="description-box">
          <div class="desc-title">商品详情</div>
          <div class="desc-content" v-html="product.detail || '暂无描述'"></div>
        </div>

        <!-- 操作按钮 -->
        <div class="action-bar">
          <button class="btn btn-want" @click="likeProduct">我想要</button>
          <button class="btn btn-buy" @click="buyProduct">立即购买</button>
          <button
            class="btn btn-star"
            :class="{ active: isStar }"
            @click="handleStar"
          >
            <i :class="isStar ? 'el-icon-star-on' : 'el-icon-star-off'"></i>
            {{ isStar ? '已收藏' : '收藏' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 评论留言区 -->
    <div class="comments-container">
      <div class="section-header">
        <span class="title">留言咨询</span>
      </div>
      <Evaluations contentType="PRODUCT" :contentId="product.id" />
    </div>

    <!-- 确认弹窗 -->
    <div>
      <el-dialog
        :show-close="true"
        :visible.sync="dialogProductOperation"
        width="720px"
        custom-class="order-dialog"
      >
        <template #title>
          <div class="dialog-title">
            <span>确认下单</span>
            <small>请核对信息并确认支付</small>
          </div>
        </template>

        <div class="dialog-body">
          <div class="dialog-content">
            <div class="dialog-left">
              <img :src="productCoverList[0]" alt="商品图" />
            </div>
            <div class="dialog-right">
              <div class="bargain-container">
                <span class="bargain">
                  {{ product.isBargain ? '支持砍价' : '不支持砍价' }}
                </span>
              </div>

              <div class="price-user">
                <span class="price-symbol">¥</span>
                <span class="price-num">{{ product.price }}</span>
                <img :src="product.userAvatar" alt="" />
                <span class="seller-name">{{ product.userName }}</span>
              </div>

              <div class="name">{{ product.productName }}</div>

              <div class="category-inventory">
                <span>分类：{{ product.categoryName }}</span>
                <span>库存：{{ product.inventory }}</span>
              </div>

              <div class="quantity-selector">
                <span class="qty-label">数量：</span>
                <el-input-number
                  v-model="buyNumber"
                  :min="1"
                  :max="product.inventory"
                  :controls="true"
                ></el-input-number>
              </div>

              <div class="address-section">
                <span class="addr-label">地址： </span>
                <el-select
                  v-model="selectedAddressId"
                  placeholder="请选择收货地址"
                  class="addr-select"
                  no-data-text="暂无地址，请先去个人中心添加"
                >
                  <el-option
                    v-for="item in addressList"
                    :key="item.id"
                    :label="
                      `${item.receiverName} ${item.receiverPhone} - ${item.region} ${item.detailAddress}`
                    "
                    :value="item.id"
                  >
                    <span
                      style="float: left; font-weight: bold; margin-right: 10px"
                      >{{ item.receiverName }}</span
                    >
                    <span
                      style="float: left; color: #8492a6; font-size: 13px; margin-right: 10px"
                      >{{ item.receiverPhone }}</span
                    >
                    <span style="float: left; color: #8492a6; font-size: 13px"
                      >{{ item.region }} {{ item.detailAddress }}</span
                    >
                    <el-tag
                      v-if="item.isDefault"
                      size="mini"
                      type="success"
                      style="float: right; margin-left: 10px"
                      >默认</el-tag
                    >
                  </el-option>
                </el-select>
              </div>

              <div class="detail">
                <span>详情：</span>
                <div
                  v-if="product.detail"
                  class="dialog-detail"
                  v-html="product.detail"
                ></div>
              </div>

              <div class="ps">
                <span>备注：</span>
                <el-input
                  class="dialog-ps"
                  type="textarea"
                  :rows="4"
                  placeholder="补充备注"
                  v-model="detail"
                >
                </el-input>
              </div>
            </div>
          </div>
        </div>

        <template #footer>
          <div class="dialog-actions">
            <button class="btn btn-secondary" @click="cancel()">取消</button>
            <button class="btn btn-primary" @click="confirm()">
              确认下单
            </button>
          </div>
        </template>
      </el-dialog>
    </div>
  </div>
</template>
<script>
import { getUserInfo } from '@/utils/storage'
import Evaluations from '@/components/Evaluations'

export default {
  components: {
    Evaluations,
  },
  name: 'ProductDetail',
  data() {
    return {
      // 路由参数
      routeParams: {},
      // 商品信息
      product: {},
      // 商品查询参数
      productQueryDto: {
        // 商品名
        productName: '',
      },
      // 商品封面列表
      productCoverList: [],
      // 选中的封面图片
      coverItem: '',
      // 选中的封面图片索引
      coverIndex: 0,
      // 判断用户是否已经收藏
      isStar: false,
      // 弹窗开关
      dialogProductOperation: false,
      // 下单数量，最小1，最大为商品库存
      buyNumber: 1,
      // 备注信息
      detail: '',
      // 地址列表数据
      addressList: [],
      // 选中的地址ID
      selectedAddressId: null,
    }
  },
  created() {
    // 拿到路由参数(商品id)
    this.getParam()
    // 浏览记录
    this.viewHistory()
    // 查询商品
    this.fetchProduct()
    // 查询是否已经收藏
    this.fetchIsStar()
  },
  beforeDestroy() {
    this.clearCarousel()
  },
  watch: {
    // 监听弹窗是否开启,若开启则关闭轮播定时器
    dialogProductOperation(val) {
      if (val) {
        this.clearCarousel()
      } else {
        this.startCarousel()
      }
    },
  },
  methods: {
    /**
     * 获取我的收货地址列表
     */
    fetchAddresses() {
      // 使用之前定义的地址查询接口
      this.$axios
        .post('/address/query', { current: 1, size: 100 })
        .then(res => {
          const { data } = res
          if (data.code === 200) {
            // 兼容返回结构 (直接数组 或 分页对象)
            let list = data.data || []
            if (data.data && data.data.records) {
              list = data.data.records
            }
            this.addressList = list

            // 自动选中默认地址，如果没有默认则选中第一个
            if (!this.selectedAddressId && list.length > 0) {
              const defaultAddr = list.find(item => item.isDefault === 1)
              this.selectedAddressId = defaultAddr ? defaultAddr.id : list[0].id
            }
          }
        })
        .catch(err => console.error('获取地址失败', err))
    },
    /**
     * 浏览记录
     */
    viewHistory() {
      //设置请求参数
      const product = {
        id: parseInt(this.routeParams.productId),
      }
      // 发送请求
      this.$axios
        .post(`/interaction/viewProduct`, product)
        .then(res => {
          // 解构响应数据
          const { data } = res
          if (data.code === 200) {
            this.fetchProduct()
            console.log('浏览记录操作成功:', data.msg)
          } else {
            console.error('浏览记录操作异常:', data.msg)
          }
        })
        .catch(error => {
          console.error('浏览记录操作异常:', error)
        })
    },
    /**
     * 立即购买按钮点击事件
     */
    buyProduct() {
      this.dialogProductOperation = true
      // 打开弹窗时加载地址
      this.fetchAddresses()
    },
    /**
     * 取消下单
     */
    cancel() {
      // 重置下单数量
      this.buyNumber = 1
      // 重置备注信息
      this.detail = ''
      // 关闭弹窗
      this.dialogProductOperation = false
    },
    /**
     * 确认下单
     */
    confirm() {
      // 校验是否选择了地址
      if (!this.selectedAddressId) {
        this.$notify({
          title: '提示',
          message: '请选择收货地址',
          type: 'warning',
        })
        return
      }

      // 设置下单参数
      const orders = {
        productId: this.routeParams.productId,
        buyNumber: this.buyNumber,
        detail: this.detail,
        // 传入地址ID
        addressId: this.selectedAddressId,
      }

      // 发起请求
      this.$axios
        .post(`/product/buyProduct`, orders)
        .then(res => {
          // 解构响应数据
          const { data } = res
          if (data.code === 200) {
            this.$notify({
              title: '下单操作',
              message: data.msg,
              type: 'success',
              duration: 1500,
            })
            this.cancel()
            this.fetchProduct()
          } else {
            this.$notify({
              title: '下单操作',
              message: data.msg,
              type: 'error',
              duration: 1500,
            })
          }
        })
        .catch(error => {
          console.error('下单异常:', error)
        })
    },
    /**
     * 我想要按钮点击事件
     */
    likeProduct() {
      // 发起请求
      this.$axios
        .post(`/interaction/likeProduct/${this.routeParams.productId}`)
        .then(res => {
          // 解构响应数据
          const { data } = res
          if (data.code === 200) {
            this.$notify({
              title: '想要操作',
              message: data.msg,
              type: 'success',
              duration: 1500,
            })
            this.fetchProduct()
          } else {
            this.$notify({
              title: '想要操作',
              message: data.msg,
              type: 'info',
              duration: 1500,
            })
          }
        })
        .catch(error => {
          console.error('我想要操作异常:', error)
        })
    },
    /**
     * 查询是否已经收藏
     */
    fetchIsStar() {
      // 获取用户信息
      const userInfo = getUserInfo()
      // 判断用户是否登录
      if (userInfo === null) {
        // 未登录
        console.log('未登录,无法查询收藏状态')
        return
      }
      // 已登录
      // 设置查询参数,需要商品id,用户id,互动行为(1:收藏,2:浏览,3:想要)
      const interactionQueryDto = {
        userId: userInfo.id,
        productId: this.routeParams.productId,
        type: 1, // 收藏
      }
      // 发起请求
      this.$axios
        .post('/interaction/query', interactionQueryDto)
        .then(res => {
          // 解构响应数据
          const { data } = res
          if (data.code === 200) {
            // 收藏过则可以查询到信息,并赋值给isStar为真
            this.isStar = data.data.length > 0
          }
        })
        .catch(error => {
          console.error('收藏查询异常:', error)
        })
    },
    /**
     * 执行收藏操作
     */
    handleStar() {
      //设置请求参数
      const product = {
        id: parseInt(this.routeParams.productId),
      }
      // 发起请求
      this.$axios
        .post(`/interaction/toggleSave`, product)
        .then(res => {
          // 解构响应数据
          const { data } = res
          if (data.code === 200) {
            // 若收藏成功,则data.data为true,否则为false
            this.isStar = data.data
            this.$notify({
              title: '收藏操作',
              message: data.msg,
              type: 'success',
              duration: 1500,
            })
            this.fetchProduct()
          }
        })
        .catch(error => {
          console.error('收藏/取消收藏异常:', error)
        })
    },
    /**
     * 开启轮播定时器
     */
    startCarousel() {
      // 每隔一定时间调用
      this.keyInterval = setInterval(() => {
        // 切换到下一张封面图片
        this.coverToRight()
      }, 5000) // 每5000毫秒（5秒）调用一次
    },
    /**
     * 清除轮播定时器
     */
    clearCarousel() {
      // 清除定时器
      if (this.keyInterval) {
        clearInterval(this.keyInterval)
        this.keyInterval = null // 重置定时器引用
      }
    },
    /**
     * 点击左箭头事件
     * 切换到上一张封面图片
     */
    coverToLeft() {
      // 索引减1
      this.coverIndex--
      // 索引越界
      if (this.coverIndex < 0) {
        this.coverIndex = this.productCoverList.length - 1
      }
      // 赋值选中图片
      this.coverItem = this.productCoverList[this.coverIndex]
    },
    /**
     * 点击右箭头事件
     * 切换到下一张封面图片
     */
    coverToRight() {
      // 索引加1
      this.coverIndex++
      // 索引越界
      if (this.coverIndex >= this.productCoverList.length) {
        this.coverIndex = 0
      }
      // 赋值选中图片
      this.coverItem = this.productCoverList[this.coverIndex]
    },
    /**
     * 点击封面图片事件
     * 赋值选中图片
     *
     * @param {Object} coverItem 封面图片对象
     */
    coverSelect(coverItem, index) {
      this.coverItem = coverItem
      this.coverIndex = index
    },
    /**
     * 解析商品封面图片
     * 将逗号分隔的封面图片字符串转换为数组
     *
     * @param {Object} product 商品对象
     */
    coverListParse(product) {
      if (product.coverList === null || product.coverList === undefined) {
        return ''
      }
      this.productCoverList = product.coverList.split(',')
    },
    /**
     * 从路径上获取路由参数(商品id)
     */
    getParam() {
      this.routeParams = this.$route.query
      // console.log('路由参数:', this.routeParams)
    },
    /**
     * 查询商品
     */
    fetchProduct() {
      // 设置查询参数
      this.productQueryDto.id = this.routeParams.productId
      // console.log('商品查询参数:', this.productQueryDto)
      // 发起请求
      this.$axios
        .post('/product/query', this.productQueryDto)
        .then(res => {
          // 解构响应数据
          const { data } = res
          if (data.code === 200) {
            this.product = data.data[0]
            // console.log('商品详情:', this.product)
            // 解析商品封面图片
            this.coverListParse(this.product)
            // 默认选中第一个封面图片
            this.coverItem = this.productCoverList[0]
            // 重置下单数量（确保与库存边界一致）
            this.buyNumber = 1
            // 启动定时器, 轮播封面图片
            this.startCarousel()
          }
        })
        .catch(error => {
          console.error('商品查询异常:', error)
        })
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

.main-container {
  display: flex;
  gap: 60px;
  align-items: flex-start;
  background: #fff;
  padding: 40px;
  border-radius: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.02);
}

/* 左侧图片区 */
.gallery-section {
  width: 500px;
  flex-shrink: 0;

  .main-image-box {
    width: 100%;
    height: 500px;
    border-radius: 20px;
    overflow: hidden;
    position: relative;
    background-color: #f8f8f8;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.05);

    .main-img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .nav-btn {
      position: absolute;
      top: 50%;
      transform: translateY(-50%);
      width: 40px;
      height: 40px;
      background: rgba(255, 255, 255, 0.8);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      opacity: 0;
      transition: all 0.3s;
      font-size: 20px;
      color: #333;

      &.prev {
        left: 15px;
      }
      &.next {
        right: 15px;
      }

      &:hover {
        background: #fff;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
    }

    &:hover .nav-btn {
      opacity: 1;
    }
  }

  .thumbnail-list {
    display: flex;
    gap: 12px;
    margin-top: 20px;
    overflow-x: auto;
    padding-bottom: 5px;

    .thumb-item {
      width: 80px;
      height: 80px;
      border-radius: 12px;
      overflow: hidden;
      cursor: pointer;
      border: 2px solid transparent;
      transition: all 0.2s;

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }

      &:hover {
        transform: translateY(-2px);
      }

      &.active {
        border-color: #ffda44;
      }
    }
  }
}

/* 右侧信息区 */
.info-section {
  flex: 1;
  padding-top: 10px;

  .product-title {
    font-size: 28px;
    font-weight: 700;
    color: #333;
    margin: 0 0 20px 0;
    line-height: 1.4;
  }

  .price-row {
    display: flex;
    align-items: flex-end;
    gap: 20px;
    margin-bottom: 30px;
    padding-bottom: 20px;
    border-bottom: 1px solid #f0f0f0;

    .price-wrapper {
      color: #ff5000;
      font-weight: 700;
      line-height: 1;

      .symbol {
        font-size: 20px;
        margin-right: 4px;
      }
      .amount {
        font-size: 40px;
      }
    }

    .tags-wrapper {
      display: flex;
      gap: 10px;
      margin-bottom: 6px;

      .tag-badge {
        padding: 4px 10px;
        border-radius: 6px;
        font-size: 12px;
        font-weight: 600;

        &.bargain {
          background: #fff9c4;
          color: #f57f17;
        }
        &.fixed {
          background: #f5f5f5;
          color: #999;
        }
        &.stock {
          background: #f0f2f5;
          color: #666;
        }
      }
    }
  }

  .stats-row {
    display: flex;
    align-items: center;
    gap: 30px;
    margin-bottom: 30px;
    padding-bottom: 20px;

    .stat-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 4px;

      .num {
        font-size: 18px;
        font-weight: 500;
        color: #333;
      }
      .label {
        font-size: 12px;
        color: #999;
      }
    }

    .divider {
      width: 1px;
      height: 20px;
      background: #eee;
    }
  }

  .seller-card {
    display: flex;
    align-items: center;
    gap: 12px;
    background: #f9f9f9;
    padding: 12px 20px;
    border-radius: 12px;
    margin-bottom: 30px;

    .seller-info {
      .name {
        font-size: 15px;
        font-weight: 600;
        color: #333;
      }
      .sub {
        font-size: 12px;
        color: #999;
        margin-top: 2px;
      }
    }
  }

  .description-box {
    margin-bottom: 40px;

    .desc-title {
      font-size: 16px;
      font-weight: 600;
      margin-bottom: 12px;
      color: #333;
    }
    .desc-content {
      font-size: 15px;
      line-height: 1.8;
      color: #555;

      white-space: pre-wrap;
    }
  }

  .action-bar {
    display: flex;
    gap: 16px;

    .btn {
      border: none;
      outline: none;
      cursor: pointer;
      font-size: 16px;
      font-weight: 600;
      border-radius: 100px;
      padding: 14px 36px;
      transition: all 0.3s;

      &.btn-want {
        background: #ffda44;
        color: #333;
        box-shadow: 0 4px 12px rgba(255, 218, 68, 0.3);

        &:hover {
          transform: translateY(-2px);
          box-shadow: 0 6px 16px rgba(255, 218, 68, 0.4);
        }
      }

      &.btn-buy {
        background: #ff5000;
        color: #fff;
        box-shadow: 0 4px 12px rgba(255, 80, 0, 0.2);

        &:hover {
          transform: translateY(-2px);
          box-shadow: 0 6px 16px rgba(255, 80, 0, 0.3);
        }
      }

      &.btn-star {
        background: #f5f5f5;
        color: #666;
        padding: 14px 24px;

        &:hover {
          background: #eee;
        }

        &.active {
          color: #ffda44;
          background: #333;
        }
      }
    }
  }
}

/* 评论区 */
.comments-container {
  margin-top: 60px;
  background: #fff;
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.02);

  .section-header {
    margin-bottom: 20px;
    padding-bottom: 15px;
    border-bottom: 1px solid #f0f0f0;

    .title {
      font-size: 20px;
      font-weight: 700;
      color: #333;
      position: relative;
      padding-left: 12px;

      &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 4px;
        bottom: 4px;
        width: 4px;
        background: #ffda44;
        border-radius: 2px;
      }
    }
  }
}

/* 弹窗美化样式 */
.order-dialog {
  .el-dialog__header {
    background: #fff;
    border-bottom: none;
    padding: 24px 30px;
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }

  .dialog-title {
    span {
      font-size: 22px;
      font-weight: 700;
      color: #333;
    }
    small {
      display: block;
      color: #999;
      font-size: 14px;
      margin-top: 4px;
      font-weight: 400;
    }
  }

  .dialog-content {
    display: flex;
    gap: 20px;
    padding: 0 30px 20px;
    align-items: flex-start;
  }

  .dialog-left {
    img {
      width: 140px;
      height: 140px;
      object-fit: cover;
      border-radius: 12px;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
      margin: 0;
    }
  }

  .dialog-right {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 8px;

    // 是否支持砍价容器
    .bargain-container {
      display: flex;
      margin-bottom: 8px;

      // 是否支持砍价
      .bargain {
        font-size: 12px;
        font-weight: 600;
        background-color: #ffda44;
        color: #333;
        padding: 4px 8px;
        border-radius: 4px;
      }
    }

    // 分类及库存
    .category-inventory {
      margin-bottom: 12px;
      font-size: 13px;
      color: #666;

      span {
        margin-right: 15px;
      }
    }

    .quantity-selector {
      display: flex;
      align-items: center;
      gap: 10px;

      .qty-label {
        font-size: 13px;
        color: #333;
        min-width: 40px;
      }

      .inventory-hint {
        font-size: 12px;
        color: #888;
      }

      /* 调整 el-input-number 宽度 */
      .el-input-number {
        width: 140px;
      }
    }

    // 新增：地址选择样式
    .address-section {
      display: flex;
      align-items: center;
      gap: 10px;
      margin-bottom: 12px; // 保持间距一致

      .addr-label {
        font-size: 13px;
        color: #333;
        min-width: 40px; // 与 qty-label 对齐
      }

      .addr-select {
        flex: 1; // 占满剩余空间

        // 深度调整输入框高度以匹配设计
        ::v-deep .el-input__inner {
          height: 36px;
          line-height: 36px;
        }
      }
    }

    // 弹窗页详情
    .detail {
      display: flex;
      align-items: center;
      gap: 12px; /* 可选：添加间距 */
    }
    .dialog-detail {
      flex: 1; /* 让详情内容占据剩余空间 */
    }

    // 弹窗页备注
    .ps {
      display: flex;
      align-items: center;
      gap: 12px; /* 可选：添加间距 */
    }
    .dialog-ps {
      flex: 1; /* 让详情内容占据剩余空间 */
    }

    .price-user {
      display: flex;
      align-items: center;
      gap: 10px;

      img {
        width: 28px;
        height: 28px;
        border-radius: 100px;
      }

      .price-symbol {
        color: #ff5000;
        font-weight: 600;
      }
      .price-num {
        font-size: 24px;
        color: #ff5000;
        font-weight: 700;
      }
      .seller-name {
        color: #666;
        font-size: 14px;
      }
    }

    .name {
      font-size: 18px;
      font-weight: 700;
      color: #333;
    }

    .dialog-detail {
      max-height: 120px;
      overflow: auto;
      background: #fff;
      padding: 8px;
      border-radius: 6px;
      border: 1px solid #f0f0f0;
      font-size: 13px;
      color: #444;
    }
  }

  .dialog-actions {
    display: flex;
    justify-content: flex-end;
    gap: 16px;
    padding: 20px 30px;
    background: #f9f9f9;
  }

  .btn {
    padding: 12px 28px;
    border-radius: 100px;
    cursor: pointer;
    border: none;
    font-weight: 600;
    font-size: 16px;
    transition: all 0.3s;
  }
  .btn-secondary {
    background: #fff;
    color: #666;
    border: 1px solid #ddd;
    &:hover {
      background: #f5f5f5;
    }
  }
  .btn-primary {
    background: #ffda44;
    color: #333;
    &:hover {
      background: #ffcd2e;
    }
  }
}
</style>
