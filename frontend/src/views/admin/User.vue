<template>
  <div class="page-wrapper">
    <!-- 查询条件及新增用户按钮 -->
    <div class="filter-card">
      <div class="filter-row">
        <!-- 登录状态下拉框 -->
        <el-select
          clearable
          class="filter-item small"
          @change="fetchFreshData"
          size="small"
          v-model="userQueryDto.isLogin"
          placeholder="登录状态"
        >
          <el-option label="正常" :value="0"></el-option>
          <el-option label="封号" :value="1"></el-option>
        </el-select>

        <!-- 禁言状态下拉框 -->
        <el-select
          clearable
          class="filter-item small"
          @change="fetchFreshData"
          size="small"
          v-model="userQueryDto.isWord"
          placeholder="禁言状态"
        >
          <el-option label="正常" :value="0"></el-option>
          <el-option label="禁言" :value="1"></el-option>
        </el-select>

        <!-- 角色下拉框 -->
        <el-select
          clearable
          class="filter-item small"
          @change="fetchFreshData"
          size="small"
          v-model="userQueryDto.userRole"
          placeholder="用户角色"
        >
          <el-option label="管理员" :value="1"></el-option>
          <el-option label="用户" :value="2"></el-option>
        </el-select>

        <!-- 日期范围筛选 -->
        <el-date-picker
          class="filter-item date-picker"
          @change="fetchFreshData"
          size="small"
          v-model="searchTime"
          type="daterange"
          range-separator="至"
          start-placeholder="注册开始"
          end-placeholder="注册结束"
        >
        </el-date-picker>

        <!-- 用户名输入框 -->
        <el-input
          size="small"
          class="filter-item input-search"
          v-model="userQueryDto.userName"
          placeholder="用户名"
          clearable
          @clear="handleFilterClear"
        >
          <el-button
            slot="append"
            @click="handleFilter"
            icon="el-icon-search"
          ></el-button>
        </el-input>

        <!-- 新增用户按钮 -->
        <button class="btn-primary" @click="add()">
          <i class="el-icon-plus"></i> 新增用户
        </button>
      </div>
    </div>

    <!-- 用户卡片列表展示 -->
    <div class="user-list-container" v-loading="loading">
      <el-empty
        v-if="!loading && tableData.length === 0"
        description="暂无用户数据"
      ></el-empty>

      <div class="user-grid" v-else>
        <div class="user-card" v-for="item in tableData" :key="item.id">
          <!-- 顶部栏：角色标签 -->
          <div class="card-top-bar">
            <div
              class="role-badge-bubble"
              :class="{ admin: item.userRole === 1 }"
            >
              <i class="el-icon-s-custom" v-if="item.userRole === 1"></i>
              <i class="el-icon-user" v-else></i>
              <span>{{ item.userRole === 1 ? '管理员' : '用户' }}</span>
            </div>
          </div>
          <!-- 卡片头部：头像与基本信息 -->
          <div class="card-header">
            <div class="avatar-wrapper">
              <el-avatar :size="56" :src="item.userAvatar"></el-avatar>
            </div>
            <div class="user-basic">
              <div class="name" :title="item.userName">{{ item.userName }}</div>
              <div class="id-text">ID: {{ item.id }}</div>
            </div>
          </div>

          <!-- 卡片内容：详细信息 -->
          <div class="card-body">
            <div class="info-row">
              <i class="el-icon-user"></i>
              <span class="value" :title="item.userAccount">{{
                item.userAccount
              }}</span>
            </div>
            <div class="info-row">
              <i class="el-icon-message"></i>
              <span class="value" :title="item.userEmail">{{
                item.userEmail
              }}</span>
            </div>
            <div class="info-row">
              <i class="el-icon-time"></i>
              <span class="value">{{ item.createTime }}</span>
            </div>
          </div>

          <!-- 卡片底部：状态与操作 -->
          <div class="card-footer">
            <div class="status-tags">
              <span class="status-tag" :class="item.isLogin ? 'red' : 'yellow'">
                {{ item.isLogin ? '封号' : '正常' }}
              </span>
              <span class="status-tag" :class="item.isWord ? 'red' : 'yellow'">
                {{ item.isWord ? '禁言' : '正常' }}
              </span>
            </div>
            <div class="actions">
              <el-button
                type="text"
                class="btn-icon"
                @click="handleStatus(item)"
                title="修改状态"
              >
                <i class="el-icon-setting"></i>
              </el-button>
              <el-button
                type="text"
                class="btn-icon"
                @click="handleEdit(item)"
                title="编辑"
              >
                <i class="el-icon-edit"></i>
              </el-button>
              <el-button
                type="text"
                class="btn-icon danger"
                @click="handleDelete(item)"
                title="删除"
              >
                <i class="el-icon-delete"></i>
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页组件 -->
      <div class="pagination-wrapper">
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

    <!-- 新增/编辑操作面板 -->
    <el-dialog
      :visible.sync="dialogUserOperation"
      width="420px"
      custom-class="premium-dialog"
      :show-close="false"
      append-to-body
      destroy-on-close
    >
      <div class="dialog-content">
        <div class="dialog-header">
          <div class="title">{{ isOperation ? '编辑用户' : '新增用户' }}</div>
          <div class="subtitle">
            {{ isOperation ? '更新用户的详细信息' : '创建一个新的用户账号' }}
          </div>
        </div>

        <div class="avatar-section">
          <el-upload
            class="avatar-uploader-custom"
            action="http://localhost:21090/api/trading-system/v1.0/file/upload"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
          >
            <div v-if="userAvatar" class="avatar-preview">
              <img :src="userAvatar" />
              <div class="hover-mask">
                <i class="el-icon-camera-solid"></i>
              </div>
            </div>
            <div v-else class="avatar-placeholder">
              <i class="el-icon-plus"></i>
              <span>上传头像</span>
            </div>
          </el-upload>
        </div>

        <div class="form-section">
          <div class="input-group">
            <span class="label">用户名</span>
            <el-input
              v-model="data.userName"
              placeholder="请输入用户名"
              clearable
            ></el-input>
          </div>
          <div class="input-group">
            <span class="label">账号</span>
            <el-input
              v-model="data.userAccount"
              placeholder="请输入登录账号"
              clearable
            ></el-input>
          </div>
          <div class="input-group">
            <span class="label">邮箱</span>
            <el-input
              v-model="data.userEmail"
              placeholder="请输入电子邮箱"
              clearable
            ></el-input>
          </div>
          <div class="input-group">
            <span class="label">密码</span>
            <el-input
              v-model="userPwd"
              type="password"
              placeholder="设置密码 (留空则不修改)"
              show-password
            ></el-input>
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

    <!-- 账号状态操作面板 -->
    <el-dialog
      :visible.sync="dialogStatusOperation"
      width="400px"
      custom-class="premium-dialog"
      :show-close="false"
      append-to-body
    >
      <div class="dialog-content">
        <div class="dialog-header">
          <div class="title">账号权限设置</div>
          <div class="subtitle">管理用户的登录、发言权限及角色</div>
        </div>

        <div class="status-list">
          <div class="status-item">
            <div class="info">
              <div class="label">封号状态</div>
              <div class="desc">开启后用户将无法登录系统</div>
            </div>
            <el-switch
              v-model="data.isLogin"
              :active-value="1"
              :inactive-value="0"
              active-color="#ff4d4f"
            >
            </el-switch>
          </div>

          <div class="status-item">
            <div class="info">
              <div class="label">禁言状态</div>
              <div class="desc">开启后用户将无法发布内容</div>
            </div>
            <el-switch
              v-model="data.isWord"
              :active-value="1"
              :inactive-value="0"
              active-color="#ff4d4f"
            >
            </el-switch>
          </div>

          <div class="status-item">
            <div class="info">
              <div class="label">管理员权限</div>
              <div class="desc">赋予用户系统管理权限</div>
            </div>
            <el-switch v-model="isAdmin" active-color="#ffda44"> </el-switch>
          </div>
        </div>

        <div class="dialog-footer">
          <el-button class="btn-cancel" @click="cannel()">取消</el-button>
          <el-button class="btn-confirm" type="primary" @click="confirmStatus()"
            >确认设置</el-button
          >
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      userPwd: '',
      userAvatar: '',
      data: {},
      filterText: '',
      isAdmin: false, // 是否是管理员标志，初始值为false
      currentPage: 1,
      pageSize: 10,
      totalItems: 0,
      dialogStatusOperation: false,
      dialogUserOperation: false, // 开关
      isOperation: false, // 开关-标识新增或修改
      tableData: [],
      searchTime: [],
      selectedRows: [],
      status: null,
      loading: false,
      userQueryDto: {}, // 搜索条件
    }
  },
  created() {
    this.fetchFreshData()
  },
  methods: {
    cannel() {
      this.data = {}
      this.userAvatar = ''
      this.userPwd = ''
      this.dialogUserOperation = false
      this.dialogStatusOperation = false
      this.isOperation = false
    },
    confirmStatus() {
      const userUpdateDto = {
        id: this.data.id,
        isLogin: this.data.isLogin,
        userRole: this.isAdmin ? 1 : 2,
        isWord: this.data.isWord,
      }
      this.$axios
        .put(`/user/backUpdate`, userUpdateDto)
        .then(res => {
          if (res.data.code === 200) {
            this.$notify({
              duration: 1500,
              title: '信息修改',
              message: '修改成功',
              type: 'success',
            })
            this.cannel()
            this.fetchFreshData()
          }
        })
        .catch(error => {
          console.log('修改状态异常：' + error)
        })
    },
    // 修改用户状态
    handleStatus(data) {
      // 设置用户角色
      this.isAdmin = data.userRole === 1
      this.dialogStatusOperation = true
      this.data = data
    },
    // 头像上传回调函数
    handleAvatarSuccess(res, file) {
      this.$notify({
        duration: 1500,
        title: '头像上传',
        message: res.code === 200 ? '上传成功' : '上传失败',
        type: res.code === 200 ? 'success' : 'error',
      })
      // 上传成功则更新用户头像
      if (res.code === 200) {
        this.userAvatar = res.data
      }
    },
    // 批量删除数据
    async batchDelete() {
      if (!this.selectedRows.length) {
        this.$message(`未选中任何数据`)
        return
      }
      const confirmed = await this.$swalConfirm({
        title: '删除用户数据',
        text: `删除后不可恢复，是否继续？`,
        icon: 'warning',
      })
      if (confirmed) {
        try {
          let ids = this.selectedRows.map(entity => entity.id)
          const response = await this.$axios.post(`/user/batchDelete`, ids)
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
          this.$message.error('用户信息删除异常：', error)
          console.error(`用户信息删除异常：`, error)
        }
      }
    },
    // 修改信息
    async updateOperation() {
      if (this.userPwd !== '') {
        const pwd = this.$md5(this.$md5(this.userPwd))
        this.data.userPwd = pwd
      } else {
        this.data.userPwd = null
      }
      this.data.userAvatar = this.userAvatar
      try {
        const response = await this.$axios.put('/user/backUpdate', this.data)
        if (response.data.code === 200) {
          this.$notify({
            duration: 1000,
            title: '信息修改',
            message: '修改成功',
            type: 'success',
          })
          this.cannel()
          this.fetchFreshData()
        }
      } catch (error) {
        console.error('修改出错:', error)
      }
    },
    // 信息新增
    async addOperation() {
      //  密码处理
      if (this.userPwd !== '') {
        this.data.userPwd = this.$md5(this.$md5(this.userPwd))
      } else {
        this.data.userPwd = null
      }
      this.data.userAvatar = this.userAvatar
      try {
        const response = await this.$axios.post('/user/insert', this.data)
        if (response.data.code === 200) {
          this.$notify({
            duration: 1000,
            title: '信息新增',
            message: '新增成功',
            type: 'success',
          })
          this.cannel()
          this.fetchFreshData()
        } else {
          this.$notify({
            duration: 1000,
            title: '信息新增',
            message: response.data.msg,
            type: 'info',
          })
        }
      } catch (error) {
        console.error('信息新增出错:', error)
        this.$message.error('提交失败，请稍后再试！')
      }
    },
    async fetchFreshData() {
      try {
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
        // 请求参数
        const params = {
          current: this.currentPage,
          size: this.pageSize,
          key: this.filterText,
          startTime: startTime,
          endTime: endTime,
          ...this.userQueryDto,
        }
        const response = await this.$axios.post('/user/query', params)
        const { data } = response
        this.tableData = data.data
        this.totalItems = data.total
      } catch (error) {
        this.$message.error('查询用户信息异常:', error)
        console.error('查询用户信息异常:', error)
      } finally {
        this.loading = false
      }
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

    add() {
      // 修复Bug：点击新增前清空残留数据
      this.data = {}
      this.userAvatar = ''
      this.userPwd = ''
      this.isOperation = false
      this.dialogUserOperation = true
    },
    handleFilter() {
      this.currentPage = 1
      this.fetchFreshData()
    },
    handleFilterClear() {
      this.filterText = ''
      this.handleFilter()
    },
    handleSizeChange(val) {
      this.pageSize = val
      this.currentPage = 1
      this.fetchFreshData()
    },
    handleCurrentChange(val) {
      this.currentPage = val
      this.fetchFreshData()
    },
    handleEdit(row) {
      this.dialogUserOperation = true
      this.isOperation = true
      row.userPwd = null
      this.userAvatar = row.userAvatar
      this.data = { ...row }
    },
    handleDelete(row) {
      this.selectedRows.push(row)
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
.filter-card {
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
    width: 180px;
    flex-shrink: 0;
    &.small {
      width: 130px;
    }
    &.date-picker {
      width: 280px;
    }
    &.input-search {
      width: 200px;
    }
  }

  /* 新增按钮样式 */
  .btn-primary {
    margin-left: auto;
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

/* 用户卡片网格布局 */
.user-list-container {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.user-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.user-card {
  background: #fff;
  border-radius: 16px;
  padding: 28px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  position: relative;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  border: 1px solid transparent;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.02);

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 12px 32px rgba(0, 0, 0, 0.08);
    z-index: 1;
  }

  .role-badge-bubble {
    position: absolute;
    top: 15px;
    right: 15px;
    padding: 5px 12px;
    border-radius: 20px;
    font-size: 10px;
    font-weight: 600;
    display: flex;
    align-items: center;
    gap: 6px;
    background: #f2f3f5;
    color: #909399;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
    transition: all 0.3s;

    &.admin {
      background: linear-gradient(135deg, #ffda44 0%, #ffc107 100%);
      color: #2c2c2c;
      box-shadow: 0 4px 12px rgba(255, 218, 68, 0.3);
    }

    i {
      font-size: 10px;
    }
  }

  .card-header {
    display: flex;
    align-items: center;
    gap: 16px;

    .avatar-wrapper {
      position: relative;
    }

    .user-basic {
      flex: 1;
      overflow: hidden;
      .name {
        font-size: 18px;
        font-weight: 700;
        color: #333;
        margin-bottom: 4px;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
      .id-text {
        font-size: 12px;
        color: #999;
      }
    }
  }

  .card-body {
    display: flex;
    flex-direction: column;
    gap: 8px;
    padding: 12px 0;
    border-top: 1px dashed #f0f0f0;
    border-bottom: 1px dashed #f0f0f0;

    .info-row {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 13px;
      color: #666;

      i {
        color: #ccc;
        font-size: 14px;
      }
      .value {
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
    }
  }

  .card-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .status-tags {
      display: flex;
      gap: 6px;
      .status-tag {
        font-size: 12px;
        padding: 2px 8px;
        border-radius: 4px;
        background: #f5f5f5;
        color: #999;

        &.yellow {
          background: #fff9c4;
          color: #d4b106;
        }
        &.red {
          background: #fff1f0;
          color: #ff4d4f;
        }
      }
    }

    .actions {
      display: flex;
      gap: 8px;
      .btn-icon {
        padding: 6px;
        font-size: 16px;
        color: #666;
        transition: all 0.2s;
        &:hover {
          color: #ffda44;
          background: #fff9c4;
          border-radius: 4px;
        }
        &.danger:hover {
          color: #ff4d4f;
          background: #fff1f0;
        }
      }
    }
  }
}

.pagination-wrapper {
  background: #fff;
  padding: 12px 24px; /* add padding */
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.03);
  display: flex;
  justify-content: flex-end;
}

/* Premium Dialog Styles */
::v-deep .premium-dialog {
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 24px 48px rgba(0, 0, 0, 0.15);

  .el-dialog__header {
    display: none; /* Hide default header */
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

.avatar-section {
  display: flex;
  justify-content: center;

  .avatar-uploader-custom {
    .el-upload {
      cursor: pointer;
      position: relative;
      overflow: hidden;
      border-radius: 50%;
      transition: transform 0.3s;

      &:hover {
        transform: scale(1.05);
      }
    }
  }

  .avatar-preview {
    width: 100px;
    height: 100px;
    border-radius: 50%;
    position: relative;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .hover-mask {
      position: absolute;
      inset: 0;
      background: rgba(0, 0, 0, 0.4);
      display: flex;
      align-items: center;
      justify-content: center;
      opacity: 0;
      transition: opacity 0.3s;
      color: #fff;
      font-size: 24px;
    }

    &:hover .hover-mask {
      opacity: 1;
    }
  }

  .avatar-placeholder {
    width: 100px;
    height: 100px;
    background: #f5f7fa;
    border: 2px dashed #e4e7ed;
    border-radius: 50%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #909399;
    transition: all 0.3s;

    i {
      font-size: 24px;
      margin-bottom: 4px;
    }

    span {
      font-size: 12px;
    }

    &:hover {
      border-color: #ffda44;
      color: #ffda44;
      background: #fff;
    }
  }
}

.form-section {
  display: flex;
  flex-direction: column;
  gap: 16px;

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

.status-list {
  display: flex;
  flex-direction: column;
  gap: 12px;

  .status-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 20px;
    background: #f9fafc;
    border-radius: 12px;
    border: 1px solid transparent;
    transition: all 0.3s;

    &:hover {
      background: #fff;
      border-color: #e4e7ed;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
    }

    .info {
      .label {
        font-size: 15px;
        font-weight: 600;
        color: #303133;
        margin-bottom: 4px;
      }
      .desc {
        font-size: 12px;
        color: #909399;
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

.btn-text {
  font-weight: 500;
  &.danger {
    color: #ff4d4f;
  }
  &:hover {
    text-decoration: underline;
  }
}
</style>
