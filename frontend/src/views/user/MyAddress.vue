<template>
  <div class="address-container">
    <div class="operation-header">
      <div class="header-left">
        <div class="title">我的收货地址</div>
        <div class="subtitle">管理您的收货信息，下单更便捷</div>
      </div>
      <button class="btn-add" @click="openDialog('add')">
        <i class="el-icon-plus"></i> 新增地址
      </button>
    </div>

    <div class="table-wrapper">
      <el-table
        :data="tableData"
        style="width: 100%"
        v-loading="loading"
        :header-cell-style="{
          background: '#f9f9f9',
          color: '#666',
          borderBottom: 'none',
          height: '40px',
          padding: '6px 0',
        }"
        :cell-style="{ padding: '8px 0' }"
      >
        <el-table-column
          prop="receiverName"
          label="收货人"
          width="120"
          align="center"
        ></el-table-column>
        <el-table-column
          prop="receiverPhone"
          label="手机号"
          width="150"
          align="center"
        ></el-table-column>
        <el-table-column
          prop="region"
          label="所在地区"
          width="180"
          align="center"
        ></el-table-column>
        <el-table-column
          prop="detailAddress"
          label="详细地址"
          align="center"
          show-overflow-tooltip
        ></el-table-column>

        <el-table-column label="标签" width="100" align="center">
          <template slot-scope="scope">
            <span v-if="scope.row.isDefault === 1" class="tag-default"
              >默认</span
            >
            <span v-else>-</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" align="center">
          <template slot-scope="scope">
            <div class="action-buttons">
              <span class="btn-text edit" @click="openDialog('edit', scope.row)"
                >编辑</span
              >
              <span class="divider">|</span>
              <span class="btn-text delete" @click="handleDelete(scope.row.id)"
                >删除</span
              >
            </div>
          </template>
        </el-table-column>

        <template slot="empty">
          <div class="empty-box">
            <i class="el-icon-location-outline empty-icon"></i>
            <p>暂无收货地址</p>
          </div>
        </template>
      </el-table>
    </div>

    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="460px"
      :close-on-click-modal="false"
      custom-class="custom-dialog-style"
      append-to-body
      top="10vh"
    >
      <el-form :model="form" ref="addressForm" :rules="rules" label-width="0">
        <el-form-item prop="receiverName" class="compact-form-item">
          <div class="form-group">
            <div class="label">收货人姓名</div>
            <el-input
              v-model="form.receiverName"
              placeholder="请输入姓名"
              class="custom-input"
            ></el-input>
          </div>
        </el-form-item>

        <el-form-item prop="receiverPhone" class="compact-form-item">
          <div class="form-group">
            <div class="label">手机号码</div>
            <el-input
              v-model="form.receiverPhone"
              placeholder="请输入11位手机号"
              class="custom-input"
              maxlength="11"
            ></el-input>
          </div>
        </el-form-item>

        <el-form-item prop="region" class="compact-form-item">
          <div class="form-group">
            <div class="label">所在地区</div>
            <el-input
              v-model="form.region"
              placeholder="省 / 市 / 区"
              class="custom-input"
            ></el-input>
          </div>
        </el-form-item>

        <el-form-item prop="detailAddress" class="compact-form-item">
          <div class="form-group">
            <div class="label">详细地址</div>
            <el-input
              type="textarea"
              :rows="2"
              v-model="form.detailAddress"
              placeholder="街道、楼牌号等"
              class="custom-input textarea-input"
              resize="none"
            ></el-input>
          </div>
        </el-form-item>

        <el-form-item class="compact-form-item" style="margin-bottom: 0;">
          <div class="form-group row-between">
            <div class="label-row">
              <span class="main-label">设为默认地址</span>
            </div>
            <el-switch
              v-model="form.isDefault"
              :active-value="1"
              :inactive-value="0"
              active-color="#ffda44"
              inactive-color="#e0e0e0"
            ></el-switch>
          </div>
        </el-form-item>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <button class="btn-cancel" @click="dialogVisible = false">取消</button>
        <button class="btn-save" @click="submitForm" :disabled="submitLoading">
          {{ submitLoading ? '保存中...' : '保 存' }}
        </button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'MyAddress',
  data() {
    return {
      loading: false,
      submitLoading: false,
      tableData: [],
      dialogVisible: false,
      dialogType: 'add',
      form: {
        id: null,
        receiverName: '',
        receiverPhone: '',
        region: '',
        detailAddress: '',
        isDefault: 0,
      },
      queryDto: {
        current: 1,
        size: 100,
      },
      rules: {
        receiverName: [
          { required: true, message: '请输入姓名', trigger: 'blur' },
        ],
        receiverPhone: [
          { required: true, message: '请输入手机号', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$/, message: '格式错误', trigger: 'blur' },
        ],
        region: [{ required: true, message: '请输入地区', trigger: 'blur' }],
        detailAddress: [
          { required: true, message: '请输入详细地址', trigger: 'blur' },
        ],
      },
    }
  },
  computed: {
    dialogTitle() {
      return this.dialogType === 'add' ? '新增地址' : '编辑地址'
    },
  },
  created() {
    this.fetchData()
  },
  methods: {
    fetchData() {
      this.loading = true
      request
        .post('/address/query', this.queryDto)
        .then(res => {
          // 解构
          const { data } = res
          if (data.code === 200) {
            this.tableData = data.data
          } else {
            this.$notify({
              title: '查询操作',
              message: data.msg,
              type: 'warning',
              duration: 1500,
            })
          }
        })
        .finally(() => {
          this.loading = false
        })
    },
    openDialog(type, row) {
      this.dialogType = type
      this.dialogVisible = true
      this.$nextTick(() => {
        if (this.$refs.addressForm) this.$refs.addressForm.clearValidate()
      })
      if (type === 'edit' && row) {
        this.form = { ...row }
      } else {
        this.form = {
          id: null,
          receiverName: '',
          receiverPhone: '',
          region: '',
          detailAddress: '',
          isDefault: 0,
        }
      }
    },
    submitForm() {
      this.$refs.addressForm.validate(valid => {
        if (valid) {
          this.submitLoading = true
          const url =
            this.dialogType === 'add' ? '/address/save' : '/address/update'
          const method = this.dialogType === 'add' ? 'post' : 'put'
          request({ url, method, data: this.form })
            .then(res => {
              // 解构
              const { data } = res
              if (data.code === 200) {
                this.$notify({
                  title: '地址操作',
                  message: data.msg,
                  type: 'success',
                  duration: 1500,
                })
                this.dialogVisible = false
                this.fetchData()
              } else {
                this.$notify({
                  title: '收藏操作',
                  message: data.msg,
                  type: 'warning',
                  duration: 1500,
                })
              }
            })
            .finally(() => {
              this.submitLoading = false
            })
        }
      })
    },
    handleDelete(id) {
      this.$confirm('确认删除该地址吗？', '提示', {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger',
      })
        .then(() => {
          request.post('/address/batchDelete', [id]).then(res => {
            // 解构
            const { data } = res
            if (data.code === 200) {
              this.$notify({
                title: '删除操作',
                message: data.msg,
                type: 'success',
                duration: 1500,
              })
              this.fetchData()
            } else {
              this.$notify({
                title: '删除操作',
                message: data.msg,
                type: 'warning',
                duration: 1500,
              })
            }
          })
        })
        .catch(() => {})
    },
  },
}
</script>

<style lang="scss" scoped>
/* 外部容器 */
.address-container {
  padding: 0;
  background: transparent;

  .operation-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
    margin-bottom: 20px;

    .header-left {
      .title {
        font-size: 18px;
        font-weight: bold;
        color: #333;
        margin-bottom: 4px;
      }
      .subtitle {
        font-size: 13px;
        color: #999;
      }
    }

    .btn-add {
      background: #ffda44;
      color: #333;
      border: none;
      border-radius: 100px;
      padding: 8px 20px;
      font-size: 13px;
      font-weight: 600;
      cursor: pointer;
      box-shadow: 0 4px 12px rgba(255, 218, 68, 0.3);
      transition: all 0.3s;
      display: flex;
      align-items: center;
      gap: 4px;

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 6px 16px rgba(255, 218, 68, 0.4);
      }
      &:active {
        transform: translateY(0);
      }
    }
  }

  .table-wrapper {
    .tag-default {
      padding: 2px 8px;
      background: #e1f3d8;
      color: #67c23a;
      border-radius: 4px;
      font-size: 12px;
    }

    .action-buttons {
      .btn-text {
        cursor: pointer;
        font-size: 13px;
        font-weight: 500;
        &.edit {
          color: #666;
          &:hover {
            color: #ffda44;
          }
        }
        &.delete {
          color: #999;
          &:hover {
            color: #f56c6c;
          }
        }
      }
      .divider {
        color: #eee;
        margin: 0 8px;
      }
    }

    .empty-box {
      padding: 30px 0;
      text-align: center;
      .empty-icon {
        font-size: 40px;
        color: #ddd;
        margin-bottom: 5px;
      }
      p {
        color: #999;
        font-size: 13px;
      }
    }
  }
}

/* ------------------------------------------------
   弹窗深度定制 - 紧凑版 (Compact Style)
   ------------------------------------------------ */
::v-deep .custom-dialog-style {
  border-radius: 16px !important;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
  overflow: hidden;

  /* 1. 修复头部间距：增加 Padding，让标题不贴边 */
  .el-dialog__header {
    padding: 20px 24px 15px !important; /* 上 右 下 左 */
    border-bottom: 1px solid #f2f2f2;
    background: #fff;
    position: relative;

    .el-dialog__title {
      font-size: 17px;
      font-weight: 700;
      color: #333;
    }

    /* 修复关闭按钮 */
    .el-dialog__headerbtn {
      top: 20px; /* 跟 padding-top 一致 */
      right: 20px; /* 跟 padding-right 一致 */
      font-size: 18px;
      z-index: 10;
      .el-dialog__close {
        color: #999;
        font-weight: bold;
      }
      &:hover .el-dialog__close {
        color: #333;
      }
    }
  }

  /* 2. 修复 Body 留白：减少上下间距 */
  .el-dialog__body {
    padding: 20px 30px 10px !important;
  }

  /* 3. 修复底部按钮区 */
  .el-dialog__footer {
    padding: 10px 30px 25px;
    border-top: none;
    text-align: right;
  }
}

/* 表单行 - 紧凑控制 */
.compact-form-item {
  margin-bottom: 12px !important; /* 核心：大幅减少行间距 (原默认约22px) */
}

.form-group {
  .label {
    font-size: 13px; /* 字体稍微改小一点点显精致 */
    color: #444;
    margin-bottom: 6px;
    font-weight: 600;
  }

  &.row-between {
    display: flex;
    justify-content: space-between;
    align-items: center;
    background: #f9f9f9;
    padding: 10px 15px; /* 缩小开关行的内边距 */
    border-radius: 10px;

    .label-row {
      .main-label {
        font-weight: 600;
        color: #333;
        font-size: 13px;
      }
    }
  }
}

/* 输入框 - 矮胖型 (Height 40px) */
::v-deep .custom-input .el-input__inner {
  background-color: #f7f8fa;
  border: 1px solid transparent;
  border-radius: 10px;
  height: 40px !important; /* 核心：高度变小 */
  line-height: 40px;
  font-size: 14px;
  color: #333;
  padding-left: 12px;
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

::v-deep .textarea-input .el-textarea__inner {
  background-color: #f7f8fa;
  border: 1px solid transparent;
  border-radius: 10px;
  padding: 10px 12px;
  font-size: 14px;
  font-family: inherit;

  &:hover {
    background-color: #fff;
    box-shadow: 0 0 0 1px #e0e0e0 inset;
  }
  &:focus {
    background-color: #fff;
    box-shadow: 0 0 0 2px #ffda44 inset;
  }
}

/* 弹窗底部按钮 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;

  .btn-save {
    background: #ffda44;
    color: #333;
    border: none;
    border-radius: 100px;
    padding: 9px 30px; /* 稍微缩小内边距 */
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    box-shadow: 0 4px 12px rgba(255, 218, 68, 0.3);
    transition: all 0.3s;

    &:hover {
      transform: translateY(-1px);
      box-shadow: 0 5px 15px rgba(255, 218, 68, 0.4);
    }
    &:active {
      transform: translateY(0);
    }
    &:disabled {
      background: #eee;
      color: #999;
      box-shadow: none;
      cursor: not-allowed;
    }
  }

  .btn-cancel {
    background: #fff;
    color: #666;
    border: 1px solid #ddd;
    border-radius: 100px;
    padding: 9px 24px;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.3s;
    &:hover {
      border-color: #999;
      color: #333;
    }
  }
}
</style>
