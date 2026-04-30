<template>
  <div class="page-wrapper">
    <!-- 信息搜索及新增按钮 -->
    <div class="filter-card">
      <div class="filter-row">
        <!-- 是否启用 -->
        <el-select
          clearable
          class="filter-item"
          @change="fetchFreshData"
          size="small"
          v-model="categoryQueryDto.isUse"
          placeholder="是否启用"
        >
          <el-option label="启用" :value="true"></el-option>
          <el-option label="不启用" :value="false"></el-option>
        </el-select>

        <!-- 搜索框 -->
        <el-input
          size="small"
          class="filter-item input-search"
          v-model="categoryQueryDto.categoryName"
          placeholder="商品分类名"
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

        <!-- 新增按钮 -->
        <button class="btn-primary" @click="add()">
          <i class="el-icon-plus"></i> 新增分类
        </button>
      </div>
    </div>

    <!-- 信息展示表格 -->
    <div class="content-card">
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

        <!-- 分类名称 -->
        <el-table-column prop="categoryName" label="分类名称"></el-table-column>

        <!-- 是否启用 -->
        <el-table-column prop="isUse" width="150" label="状态">
          <template slot-scope="scope">
            <el-tag
              :type="scope.row.isUse ? 'success' : 'info'"
              effect="plain"
              size="small"
            >
              {{ scope.row.isUse ? '已启用' : '未启用' }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 操作栏 -->
        <el-table-column label="操作" width="150" align="center">
          <template slot-scope="scope">
            <el-button
              type="text"
              class="btn-icon"
              @click="handleEdit(scope.row)"
              title="编辑"
            >
              <i class="el-icon-edit"></i>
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

    <!-- 新增/修改操作面板 -->
    <el-dialog
      :visible.sync="dialogCategoryOperation"
      width="400px"
      custom-class="premium-dialog"
      :show-close="false"
      append-to-body
    >
      <div class="dialog-content">
        <div class="dialog-header">
          <div class="title">{{ isOperation ? '编辑分类' : '新增分类' }}</div>
          <div class="subtitle">
            {{ isOperation ? '修改商品分类信息' : '创建新的商品分类' }}
          </div>
        </div>

        <div class="form-section">
          <div class="input-group">
            <span class="label">分类名称</span>
            <el-input
              v-model="data.categoryName"
              placeholder="请输入商品分类名"
              clearable
            ></el-input>
          </div>
          <div class="input-group">
            <span class="label">状态设置</span>
            <div class="switch-wrapper">
              <span class="switch-text">是否启用</span>
              <el-switch
                v-model="data.isUse"
                active-color="#ffda44"
                inactive-color="#dcdfe6"
              >
              </el-switch>
            </div>
          </div>
        </div>

        <div class="dialog-footer">
          <el-button class="btn-cancel" @click="cannel()">取消</el-button>
          <el-button
            class="btn-confirm"
            type="primary"
            @click="isOperation ? updateOperation() : addOperation()"
          >
            {{ isOperation ? '保存变更' : '立即创建' }}
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      // 当前操作的数据对象（新增或编辑）
      data: {},
      // 当前页码
      currentPage: 1,
      // 页码大小
      pageSize: 10,
      // 总条数
      totalItems: 0,
      // 控制新增/编辑对话框的显示开关
      dialogCategoryOperation: false,
      // 标识当前操作类型：false=新增，true=编辑
      isOperation: false,
      // 表格数据
      tableData: [],
      // 待删除的数据行
      deleteRows: [],
      // 商品查询条件对象
      categoryQueryDto: {},
    }
  },
  created() {
    // 页面加载时，获取数据
    this.fetchFreshData()
  },
  methods: {
    /**
     * 取消操作,重置数据,关闭修改对话框
     */
    cannel() {
      this.data = {}
      this.dialogCategoryOperation = false
      this.isOperation = false
    },

    /**
     * 商品分类新增操作
     */
    addOperation() {
      this.$axios
        .post('/category/save', this.data)
        .then(res => {
          const { data } = res
          if (data.code === 200) {
            this.$notify.success({
              // 通知持续时间
              duration: 1000,
              title: '新增操作',
              message: data.msg,
            })
          } else {
            this.$notify.info({
              title: '新增操作',
              message: data.msg,
            })
          }
        })
        .catch(error => {
          this.$notify.error({
            title: '新增操作',
            message: error,
          })
        })
      // 刷新页面数据
      this.fetchFreshData()
      this.cannel()
    },

    // 批量删除数据
    async batchDelete() {
      if (!this.deleteRows.length) {
        this.$message(`未选中任何数据`)
        return
      }
      const confirmed = await this.$swalConfirm({
        title: '删除商品分类数据',
        text: `删除后不可恢复，是否继续？`,
        icon: 'warning',
      })
      if (confirmed) {
        try {
          let ids = this.deleteRows.map(entity => entity.id)
          const response = await this.$axios.post(`/category/batchDelete`, ids)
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
          this.$message.error('商品分类信息删除异常：', error)
          console.error(`商品分类信息删除异常：`, error)
        }
      }
    },

    /**
     * 商品分类修改操作
     */
    updateOperation() {
      this.$axios
        .put('/category/update', this.data)
        .then(res => {
          const { data } = res
          if (data.code === 200) {
            this.$notify.success({
              // 通知持续时间
              duration: 1000,
              title: '修改操作',
              message: data.msg,
            })
          }
        })
        .catch(error => {
          this.$notify.error({
            title: '修改操作',
            message: error,
          })
        })
      // 刷新页面数据
      this.cannel()
      this.fetchFreshData()
    },

    /**
     * 商品分类查询操作
     */
    fetchFreshData() {
      this.categoryQueryDto.current = this.currentPage
      this.categoryQueryDto.size = this.pageSize
      this.$axios
        .post('/category/query', this.categoryQueryDto)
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
    },

    // 新增
    add() {
      // 打开新增对话框
      this.dialogCategoryOperation = true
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
     * 编辑操作
     *
     * @param {Object} row 被编辑的行数据
     */
    handleEdit(row) {
      // 打开编辑对话框
      this.dialogCategoryOperation = true
      // 设置为编辑模式
      this.isOperation = true
      // 复制数据到编辑框
      this.data = { ...row }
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
    flex-wrap: wrap;
    gap: 16px;
    flex-wrap: nowrap;
    gap: 12px;
    align-items: center;
    overflow-x: auto;
    padding-bottom: 4px;
  }

  .filter-item {
    width: 200px;
    flex-shrink: 0;
    &.input-search {
      width: 240px;
    }
  }

  /* 新增按钮样式 */
  .btn-primary {
    margin-left: auto; /* 推到最右边 */
    flex-shrink: 0;
    background-color: #ffda44;
    color: #333;
    border: none;
    padding: 10px 24px;
    border-radius: 8px;
    font-weight: 600;
    cursor: pointer;
    display: flex;
    align-items: center;
    gap: 6px;
    transition: all 0.3s;
    box-shadow: 0 4px 10px rgba(255, 218, 68, 0.3);

    &:hover {
      background-color: #ffcd2e;
      transform: translateY(-2px);
      box-shadow: 0 6px 15px rgba(255, 218, 68, 0.4);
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

.pagination-container {
  margin-top: 24px;
  text-align: right;
  padding-right: 10px;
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

/* Premium Dialog Styles */
::v-deep .premium-dialog {
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 24px 48px rgba(0, 0, 0, 0.15);

  .el-dialog__header {
    display: none;
  }

  .el-dialog__body {
    padding: 0;
  }
}

.dialog-content {
  padding: 32px;
  background: #fff;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.dialog-header {
  text-align: center;
  margin-bottom: 8px;

  .title {
    font-size: 22px;
    font-weight: 700;
    color: #1a1a1a;
    margin-bottom: 8px;
    letter-spacing: -0.5px;
  }

  .subtitle {
    font-size: 14px;
    color: #999;
  }
}

.form-section {
  display: flex;
  flex-direction: column;
  gap: 20px;

  .input-group {
    display: flex;
    flex-direction: column;
    gap: 8px;

    .label {
      font-size: 13px;
      font-weight: 600;
      color: #606266;
      margin-left: 4px;
    }

    .switch-wrapper {
      display: flex;
      justify-content: space-between;
      align-items: center;
      background: #f9fafc;
      padding: 12px 16px;
      border-radius: 12px;
      border: 1px solid #f0f0f0;

      .switch-text {
        font-size: 14px;
        color: #606266;
      }
    }

    ::v-deep .el-input__inner {
      background: #f5f7fa;
      border: 1px solid transparent;
      height: 44px;
      border-radius: 12px;
      padding: 0 16px;
      font-size: 14px;
      transition: all 0.3s;

      &:focus {
        background: #fff;
        border-color: #ffda44;
        box-shadow: 0 0 0 3px rgba(255, 218, 68, 0.15);
      }
    }
  }
}

.dialog-footer {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 12px;

  .el-button {
    border: none;
    width: 130px;
    height: 44px;
    padding: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: 600;
    border-radius: 12px;
    font-size: 15px;

    &.btn-cancel {
      background: #f5f7fa;
      color: #606266;
      &:hover {
        background: #e4e7ed;
      }
    }

    &.btn-confirm {
      background: #ffda44;
      color: #333;
      box-shadow: 0 4px 12px rgba(255, 218, 68, 0.3);
      &:hover {
        background: #ffcd2e;
        transform: translateY(-1px);
        box-shadow: 0 6px 16px rgba(255, 218, 68, 0.4);
      }
      &:active {
        transform: translateY(0);
      }
    }
  }
}
</style>
