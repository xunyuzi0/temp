<template>
  <div class="page-wrapper">
    <!-- 筛选搜索区 -->
    <div class="filter-card">
      <div class="filter-row">
        <el-date-picker
          class="filter-item date-picker"
          @change="fetchFreshData"
          size="small"
          v-model="searchTime"
          type="daterange"
          range-separator="至"
          start-placeholder="评论开始"
          end-placeholder="评论结束"
        >
        </el-date-picker>
        <el-input
          size="small"
          class="filter-item input-search"
          v-model="evaluationsQueryDto.content"
          placeholder="评论内容"
          clearable
          @clear="handleFilter"
        >
          <el-button
            slot="append"
            @click="handleFilter"
            icon="el-icon-search"
          ></el-button>
        </el-input>
      </div>
    </div>

    <!-- 数据表格区 -->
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
        <el-table-column
          prop="content"
          label="评论内容"
          min-width="300"
          show-overflow-tooltip
        >
          <template slot-scope="scope">
            <span class="content-text">{{ scope.row.content }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="upvoteList" width="100" label="点赞数">
          <template slot-scope="scope">
            <div class="upvote-badge">
              <i class="el-icon-thumb"></i>
              <span>{{
                scope.row.upvoteList
                  ? scope.row.upvoteList.split(',').length
                  : 0
              }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="contentType" width="150" label="来源类型">
          <template slot-scope="scope">
            <el-tag size="small" effect="plain" type="info">{{
              scope.row.contentType
            }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="互动用户" width="150">
          <template slot-scope="scope">
            <div class="user-interaction">
              <span class="user-name">{{ scope.row.userName }}</span>
              <span v-if="scope.row.replierName" class="reply-arrow"
                ><i class="el-icon-right"></i
              ></span>
              <span v-if="scope.row.replierName" class="replier-name">{{
                scope.row.replierName
              }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column
          prop="createTime"
          :sortable="true"
          width="200"
          label="评论时间"
        >
          <template slot-scope="scope">
            <span class="time-text">{{ scope.row.createTime }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="parentId" width="100" label="层级">
          <template slot-scope="scope">
            <el-tag
              size="small"
              :type="scope.row.parentId === null ? 'warning' : ''"
              effect="light"
            >
              {{ scope.row.parentId === null ? '主评' : '回复' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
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
      <el-pagination
        class="pagination-container"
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
</template>

<script>
export default {
  data() {
    return {
      loading: false,
      filterText: '', // 搜索关键词
      tableData: [], // 表格数据，存储查询回来的数据
      currentPage: 1, // 当前页
      pageSize: 10, // 页面大小
      totalItems: 0, // 总共的数据大小
      searchTime: [], // 搜索时间
      deletedRows: [], // 删除的数据
      evaluationsQueryDto: {}, // 搜索的条件对象
    }
  },
  created() {
    this.fetchFreshData()
  },
  methods: {
    // 批量删除数据
    async batchDelete() {
      if (!this.deletedRows.length) {
        this.$message(`未选中任何数据`)
        return
      }
      const confirmed = await this.$swalConfirm({
        title: '删除评论数据',
        text: `删除后不可恢复，是否继续？`,
        icon: 'warning',
      })
      if (confirmed) {
        try {
          let ids = this.deletedRows.map(entity => entity.id)
          const response = await this.$axios.post(
            `/evaluations/batchDelete`,
            ids,
          )
          if (response.data.code === 200) {
            this.$notify({
              duration: 1000,
              title: '信息删除',
              message: '删除成功',
              type: 'success',
            })
            this.deletedRows = []
            this.fetchFreshData()
            return
          }
        } catch (e) {
          console.error(`评论信息删除异常：`, e)
        }
      }
      this.deletedRows = []
    },
    resetQueryCondition() {
      this.filterText = ''
      this.searchTime = ''
      this.fetchFreshData()
    },
    async updateOperation() {
      try {
        const response = await this.$axios.put('/evaluations/update', this.data)
        this.$message[response.data.code === 200 ? 'success' : 'error'](
          response.data.msg,
        )
        if (response.data.code === 200) {
          this.closeDialog()
          this.fetchFreshData()
          this.clearFormData()
        }
      } catch (error) {
        console.error('提交表单时出错:', error)
        this.$message.error('提交失败，请稍后再试！')
      }
    },
    async addOperation() {
      this.data.tag = this.dynamicTags.join(',')
      try {
        const response = await this.$axios.post('/evaluations/save', this.data)
        this.$message[response.data.code === 200 ? 'success' : 'error'](
          response.data.msg,
        )
        if (response.data.code === 200) {
          this.closeDialog()
          this.fetchFreshData()
          this.clearFormData()
        }
      } catch (error) {
        console.error('提交表单时出错:', error)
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
          startTime: startTime,
          endTime: endTime,
          ...this.evaluationsQueryDto,
        }
        // 使用await等待请求完成
        let response = await this.$axios.post('/evaluations/query', params)
        const { data } = response
        this.tableData = data.data
        this.totalItems = data.total
      } catch (error) {
        console.error('查询异常:', error)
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

    handleFilter() {
      this.currentPage = 1
      this.fetchFreshData()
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
    async handleDelete(row) {
      this.deletedRows.push(row)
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
  border: 1px solid #f0f0f0;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.03);
}

/* 筛选区样式 */
.filter-card {
  .filter-row {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    align-items: center;
  }

  .filter-item {
    width: 200px;
    &.date-picker {
      width: 280px;
    }
    &.input-search {
      width: 240px;
    }
  }
}

/* 表格样式优化 */
.content-text {
  color: #333;
  font-size: 14px;
  line-height: 1.5;
}

.upvote-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #ff9800;
  font-weight: 600;
  background: #fff7e6;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 12px;
}

.user-interaction {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;

  .user-name {
    font-weight: 600;
    color: #333;
  }

  .reply-arrow {
    color: #909399;
    font-size: 12px;
  }

  .replier-name {
    color: #606266;
  }
}

.time-text {
  color: #909399;
  font-size: 13px;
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

  &.danger {
    color: #ff4d4f;
    &:hover {
      background: #fff1f0;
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
</style>
