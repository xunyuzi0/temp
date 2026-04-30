<template>
  <div class="page-wrapper">
    <div class="section-header">
      <div class="title">发布商品</div>
      <div class="subtitle">填写商品信息，快速发布闲置宝贝</div>
    </div>

    <div class="form-card">
      <div class="form-content">
        <div class="left-column">
          <div class="form-group">
            <div class="label">商品名称</div>
            <el-input
              v-model="product.productName"
              placeholder="请输入商品名称，如：99新 iPhone 13"
              class="custom-input"
            ></el-input>
          </div>

          <div class="form-group">
            <div class="label">商品分类</div>
            <el-select
              v-model="product.categoryId"
              placeholder="请选择分类"
              class="custom-select"
              popper-class="custom-dropdown"
            >
              <el-option
                v-for="category in categoryList"
                :key="category.id"
                :label="category.categoryName"
                :value="category.id"
              >
              </el-option>
            </el-select>
          </div>

          <div class="form-row">
            <div class="form-group half">
              <div class="label">价格 (¥)</div>
              <el-input
                v-model="product.price"
                placeholder="0.00"
                class="custom-input"
                type="number"
              ></el-input>
            </div>

            <div class="form-group half">
              <div class="label">库存</div>
              <el-input-number
                ref="inventoryRef"
                v-model="product.inventory"
                :min="1"
                :max="100000"
                class="custom-number-input"
                :class="{ 'is-active-force': isInventoryActive }"
              ></el-input-number>
            </div>
          </div>

          <div class="form-group switch-group" style="margin-top:15px">
            <div class="label">接受议价</div>
            <el-switch
              v-model="product.isBargain"
              :active-value="1"
              :inactive-value="0"
              active-color="#ffda44"
              inactive-color="#eee"
            ></el-switch>
          </div>

          <div class="form-group switch-group" style="margin-top:15px">
            <div class="label">商品新旧程度</div>
            <el-input-number
              v-model="product.newness"
              :min="0"
              :max="10"
              class="custom-number-input"
            >
            </el-input-number>
          </div>
        </div>

        <div class="right-column">
          <div class="form-group">
            <div class="label">
              商品图片 <span class="sub-label">(首张将作为封面)</span>
            </div>
            <el-upload
              action="http://localhost:21090/api/trading-system/v1.0/file/upload"
              list-type="picture-card"
              :on-success="handlePictureUploadSuccess"
              :on-preview="handlePictureCardPreview"
              :on-remove="handleRemove"
              :file-list="product.coverList"
              class="custom-upload"
            >
              <i class="el-icon-plus"></i>
            </el-upload>
            <el-dialog :visible.sync="dialogVisible" append-to-body>
              <img width="100%" :src="dialogImageUrl" alt="" />
            </el-dialog>
          </div>

          <div class="form-group">
            <div class="label">商品详情</div>
            <div class="editor-wrapper">
              <Editor
                :receiveContent="product.detail"
                @on-receive="onReceive"
              />
            </div>
          </div>
        </div>
      </div>

      <div class="form-footer">
        <button class="btn-publish" @click="postProduct">立即发布</button>
      </div>
    </div>
  </div>
</template>

<script>
import Editor from '@/components/Editor'

export default {
  components: {
    Editor,
  },
  name: 'PostProduct',
  data() {
    return {
      product: {
        productName: '',
        categoryId: null,
        inventory: 1,
        price: null,
        isBargain: 0,
        coverList: [],
        detail: '',
        newness: 9,
      },
      dialogImageUrl: '',
      dialogVisible: false,
      categoryList: [],

      // 新增：用于控制库存输入框是否处于激活（黄色）状态
      isInventoryActive: false,
    }
  },
  created() {
    this.fetchCategoryList()
  },
  // 1. 在 mounted 中添加全局点击监听
  mounted() {
    document.addEventListener('mousedown', this.handleGlobalClick)
  },
  // 2. 在组件销毁前移除监听，防止内存泄漏
  beforeDestroy() {
    document.removeEventListener('mousedown', this.handleGlobalClick)
  },
  computed: {
    coverListString() {
      return this.product.coverList.join(',')
    },
  },
  methods: {
    // 3. 处理全局点击逻辑
    handleGlobalClick(e) {
      // 获取库存组件的 DOM 元素
      const inventoryEl = this.$refs.inventoryRef && this.$refs.inventoryRef.$el

      // 如果点击的目标在库存组件内部，则设为激活状态
      if (inventoryEl && inventoryEl.contains(e.target)) {
        this.isInventoryActive = true
      } else {
        // 否则（点击了外部），取消激活状态
        this.isInventoryActive = false
      }
    },
    handleNewnessChange(value) {
      // 确保 newness 在 0-10 的范围内
      if (value < 0) {
        this.product.newness = 0
      } else if (value > 10) {
        this.product.newness = 10
      }
    },

    fetchCategoryList() {
      this.$axios
        .post('/category/query', {})
        .then(res => {
          const { data } = res
          if (data.code === 200) {
            this.categoryList = data.data
          }
        })
        .catch(error => {
          console.log('查询商品类别信息异常', error)
        })
    },
    handlePictureUploadSuccess(response) {
      this.product.coverList.push(response.data)
    },
    handleRemove(file, fileList) {
      console.log(file, fileList)
    },
    handlePictureCardPreview(file) {
      this.dialogImageUrl = file.url
      this.dialogVisible = true
    },
    onReceive(detail) {
      this.product.detail = detail
    },
    handleSwitchChange(value) {
      this.product.isBargain = value ? 1 : 0
    },
    postProduct() {
      // 校验逻辑保持不变...
      if (!this.product.productName) {
        this.$notify.info({
          title: '发布操作',
          message: '请填写产品名',
          duration: 1500,
        })
        return
      }
      if (!this.product.categoryId) {
        this.$notify.info({
          title: '发布操作',
          message: '请选择产品分类',
          duration: 1500,
        })
        return
      }
      if (!this.product.price) {
        this.$notify.info({
          title: '发布操作',
          message: '请填写价格',
          duration: 1500,
        })
        return
      }
      if (!this.product.coverList.length) {
        this.$notify.info({
          title: '发布操作',
          message: '请上传产品封面',
          duration: 1500,
        })
        return
      }
      if (!this.product.detail) {
        this.$notify.info({
          title: '发布操作',
          message: '请填写产品详情',
          duration: 1500,
        })
        return
      }

      const postData = {
        ...this.product,
        coverList: this.coverListString,
      }

      this.$axios
        .post('/product/save', postData)
        .then(res => {
          const { data } = res
          if (data.code === 200) {
            this.$notify.success({
              title: '发布操作',
              message: data.msg,
            })
            // 跳转到我的商品页面
            this.$router.push('/myProduct')
          }
        })
        .catch(error => {
          this.$notify.error({
            title: '发布操作',
            message: '发布失败',
          })
          console.log('商品发布异常', error)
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

.form-card {
  background: #fff;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.02);
}

.form-content {
  display: flex;
  gap: 60px;
}

.left-column,
.right-column {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 36px;
}

.form-group {
  .label {
    font-size: 15px;
    font-weight: 600;
    color: #333;
    margin-bottom: 10px;

    .sub-label {
      font-size: 12px;
      color: #999;
      font-weight: 400;
      margin-left: 6px;
    }
  }
}

.form-row {
  display: flex;
  gap: 20px;
  .half {
    flex: 1;
  }
}

/* =================================================================
   输入框样式 (Input, Select, Number)
   ================================================================= */

/* 1. 基础状态：浅灰色背景 */
::v-deep .custom-input .el-input__inner,
::v-deep .custom-select .el-input__inner,
::v-deep .custom-number-input .el-input__inner {
  background-color: #f7f8fa;
  border: 1px solid transparent;
  border-radius: 12px;
  height: 46px;
  line-height: 46px;
  font-size: 15px;
  color: #333;
  transition: all 0.3s;
}

/* 2. 鼠标悬停 (Hover)：显示灰色边框 */
::v-deep .custom-input:hover .el-input__inner,
::v-deep .custom-select:hover .el-input__inner,
::v-deep .custom-number-input:hover .el-input__inner {
  background-color: #fff;
  box-shadow: 0 0 0 1px #e0e0e0 inset;
}

/* 3. 聚焦状态 (Focus)：普通输入框聚焦显示黄色 */
::v-deep .custom-input .el-input__inner:focus,
::v-deep .custom-select .el-input.is-focus .el-input__inner {
  background-color: #fff;
  border-color: transparent !important;
  box-shadow: 0 0 0 2px #ffda44 inset !important;
  outline: none;
}

/* =================================================================
   【完美修复】库存 Input Number 交互逻辑
   逻辑：通过 JS 判断 is-active-force 类名是否存在，强制锁定黄色样式
   ================================================================= */

/* 1. 当 JS 判断处于激活状态时 (is-active-force)，强制 Input 变黄 */
::v-deep .custom-number-input.is-active-force .el-input__inner {
  background-color: #fff !important;
  border-color: transparent !important;
  box-shadow: 0 0 0 2px #ffda44 inset !important;
}

/* 2. 当处于激活状态时，无论鼠标如何操作按钮，都保持黄色，禁止变回蓝色/灰色 */
::v-deep .custom-number-input.is-active-force {
  .el-input-number__decrease:hover ~ .el-input .el-input__inner,
  .el-input-number__increase:hover ~ .el-input .el-input__inner,
  .el-input-number__decrease:active ~ .el-input .el-input__inner,
  .el-input-number__increase:active ~ .el-input .el-input__inner {
    border-color: transparent !important;
    box-shadow: 0 0 0 2px #ffda44 inset !important; /* 强制维持黄色 */
  }
}

/* 3. 未激活状态下的 Hover：修正 Element 默认的蓝色边框，改为我们想要的灰色 */
::v-deep .custom-number-input:not(.is-active-force) {
  .el-input-number__decrease:hover ~ .el-input .el-input__inner,
  .el-input-number__increase:hover ~ .el-input .el-input__inner {
    border-color: transparent !important;
    box-shadow: 0 0 0 1px #e0e0e0 inset !important;
  }
}
/* ================================================================= */

::v-deep .custom-select {
  width: 100%;
}

::v-deep .custom-number-input {
  width: 100%;
  line-height: 46px;

  .el-input__inner {
    text-align: center;
    padding-left: 50px;
    padding-right: 50px;
  }

  .el-input-number__decrease,
  .el-input-number__increase {
    background: transparent;
    border: none;
    width: 46px;
    height: auto;
    top: 1px;
    bottom: 1px;
    line-height: 44px;
    color: #666;
    font-size: 18px;
    border-radius: 12px;
    outline: none !important;

    &:hover,
    &:active {
      color: #333;
      background-color: rgba(0, 0, 0, 0.05);
    }
  }
}

.switch-group {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #f9f9f9;
  padding: 15px 20px;
  border-radius: 12px;

  .label {
    margin-bottom: 0;
  }
}

.newness-group {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 15px 20px;
  border-radius: 12px;
}

/* 图片上传美化 */
::v-deep .custom-upload .el-upload--picture-card {
  background-color: #f7f8fa;
  border: 1px dashed #dcdfe6;
  border-radius: 12px;
  width: 100px;
  height: 100px;
  line-height: 100px;

  &:hover {
    border-color: #ffda44;
    color: #ffda44;
  }
}
::v-deep .custom-upload .el-upload-list--picture-card .el-upload-list__item {
  width: 100px;
  height: 100px;
  border-radius: 12px;
}

.editor-wrapper {
  height: 400px;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid #f0f0f0;
  display: flex;
  flex-direction: column;
}

.form-footer {
  margin-top: 40px;
  display: flex;
  justify-content: center;
}

.btn-publish {
  background: #ffda44;
  color: #333;
  border: none;
  border-radius: 100px;
  padding: 14px 60px;
  font-size: 18px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 4px 15px rgba(255, 218, 68, 0.4);
  transition: all 0.3s;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 20px rgba(255, 218, 68, 0.5);
  }
  &:active {
    transform: translateY(0);
  }
}
</style>
