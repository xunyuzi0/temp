<template>
  <div class="page-wrapper">
    <!-- 信息搜索 -->
    <div class="filter-card">
      <div class="filter-row">
        <!-- 互动行为筛选下拉框 -->
        <el-select
          clearable
          class="filter-item"
          @change="handleFilterClear"
          size="small"
          v-model="interactionQueryDto.type"
          placeholder="互动行为"
        >
          <el-option label="收藏" :value="1"></el-option>
          <el-option label="浏览" :value="2"></el-option>
          <el-option label="想要" :value="3"></el-option>
        </el-select>

        <!-- 时间范围搜索 -->
        <el-date-picker
          class="filter-item date-picker"
          @change="fetchFreshData"
          size="small"
          v-model="searchTime"
          type="daterange"
          range-separator="至"
          start-placeholder="互动开始"
          end-placeholder="互动结束"
        >
        </el-date-picker>

        <!-- 用户名搜索框及按钮 -->
        <el-input
          size="small"
          class="filter-item input-search"
          v-model="interactionQueryDto.userName"
          placeholder="用户名"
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

        <!-- 商品名搜索框及按钮 -->
        <el-input
          size="small"
          class="filter-item input-search"
          v-model="interactionQueryDto.productName"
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
          textAlign: 'center',
        }"
      >
        <!-- 序号 -->
        <el-table-column type="index" width="80" label="序号" align="center">
        </el-table-column>

        <!-- 用户头像 -->
        <el-table-column
          prop="userAvatar"
          width="100"
          label="头像"
          align="center"
        >
          <template slot-scope="scope">
            <el-avatar
              :size="36"
              :src="scope.row.userAvatar"
              style="vertical-align: middle;"
            ></el-avatar>
          </template>
        </el-table-column>

        <!-- 用户id -->
        <el-table-column
          prop="userId"
          width="100"
          label="用户ID"
          align="center"
        ></el-table-column>

        <!-- 用户名 -->
        <el-table-column
          prop="userName"
          width="150"
          label="用户名"
        ></el-table-column>

        <!-- 互动行为类型 -->
        <el-table-column prop="type" width="150" label="互动行为">
          <template slot-scope="scope">
            <el-tag
              v-if="scope.row.type === 1"
              type="warning"
              effect="plain"
              size="small"
              ><i class="el-icon-star-off"></i> 收藏</el-tag
            >
            <el-tag
              v-else-if="scope.row.type === 2"
              type="info"
              effect="plain"
              size="small"
              ><i class="el-icon-view"></i> 浏览</el-tag
            >
            <el-tag
              v-else-if="scope.row.type === 3"
              type="danger"
              effect="plain"
              size="small"
              ><i class="el-icon-shopping-cart-2"></i> 想要</el-tag
            >
            <span v-else>{{ setTypeName(scope.row.type) }}</span>
          </template>
        </el-table-column>

        <!-- 商品名 -->
        <el-table-column prop="productName" label="商品名"></el-table-column>

        <!-- 互动时间 -->
        <el-table-column
          prop="createTime"
          label="互动时间"
          width="200"
        ></el-table-column>

        <!-- 操作栏 -->
        <el-table-column label="操作" width="100" align="center">
          <template slot-scope="scope">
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
  </div>
</template>

<script>
export default {
  data() {
    return {
      loading: false,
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
      interactionQueryDto: {},
      // 时间范围搜索
      searchTime: [],
    }
  },
  created() {
    // 页面加载时，获取数据
    this.fetchFreshData()
  },
  methods: {
    /**
     * 设置展示的互动行为类型名称
     */
    setTypeName(type) {
      switch (type) {
        case 1:
          return '收藏'
        case 2:
          return '浏览'
        case 3:
          return '想要'
      }
    },

    /**
     * 批量删除数据
     */
    async batchDelete() {
      if (!this.deleteRows.length) {
        this.$message(`未选中任何数据`)
        return
      }
      const confirmed = await this.$swalConfirm({
        title: '删除互动行为数据',
        text: `删除后不可恢复，是否继续？`,
        icon: 'warning',
      })
      if (confirmed) {
        try {
          let ids = this.deleteRows.map(entity => entity.id)
          const response = await this.$axios.post(
            `/interaction/batchDelete`,
            ids,
          )
          if (response.data.code === 200) {
            this.$notify({
              duration: 1000,
              title: '删除操作',
              message: '互动行为删除成功',
              type: 'success',
            })
            this.fetchFreshData()
            return
          }
        } catch (error) {
          this.$message.error('互动行为删除异常：', error)
          console.error(`互动行为删除异常：`, error)
        }
      }
    },

    /**
     * 互动行为查询操作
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

      this.interactionQueryDto.current = this.currentPage
      this.interactionQueryDto.size = this.pageSize
      this.interactionQueryDto.startTime = startTime
      this.interactionQueryDto.endTime = endTime

      this.$axios
        .post('/interaction/query', this.interactionQueryDto)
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
</style>
