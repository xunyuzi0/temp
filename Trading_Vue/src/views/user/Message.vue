<template>
  <div class="page-wrapper">
    <div class="section-header">
      <div class="header-left">
        <div class="title">消息通知</div>
        <div class="subtitle">系统通知与互动消息</div>
      </div>
      <button class="btn-clear" @click="messageAllIsRead">
        <i class="el-icon-s-open"></i> 全部已读
      </button>
    </div>

    <!-- 消息列表 -->
    <div class="message-list">
      <el-empty
        v-if="messageList.length === 0"
        description="暂无消息"
      ></el-empty>

      <div
        class="message-card"
        v-for="(message, index) in messageList"
        :key="index"
        :class="{ 'is-read': message.isRead }"
        @click="messageIsRead(message)"
      >
        <div class="icon-box">
          <i class="el-icon-message-solid"></i>
        </div>
        <div class="content-box">
          <div class="message-text">{{ message.content }}</div>
          <div class="message-time">{{ message.createTime }}</div>
        </div>
      </div>
    </div>
  </div>
</template>
<script>
export default {
  name: 'Message',
  data() {
    return {
      // 消息数据
      messageList: [],
    }
  },
  created() {
    // 查询消息列表
    this.queryMessageList()
  },
  methods: {
    /**
     * 标记消息为已读
     */
    messageIsRead(message) {
      // 检查是否已读
      if (message.isRead) {
        this.$notify({
          title: '已读操作',
          message: '该消息已读',
          type: 'info',
          duration: 1500,
        })
        return
      }

      // 发起请求
      this.$axios
        .post(`/message/setRead`, message)
        .then(res => {
          // 解构响应数据
          const { data } = res
          if (data.code === 200) {
            // 提示成功
            this.$notify({
              title: '已读操作',
              message: data.msg,
              type: 'success',
              duration: 1500,
            })
            // 重新查询消息列表
            this.queryMessageList()
          }
        })
        .catch(error => {
          console.error('查询消息异常:', error)
        })
    },
    /**
     * 标记所有消息为已读
     */
    messageAllIsRead() {
      // 发起请求
      this.$axios
        .post(`/message/setAllRead`, {})
        .then(res => {
          // 解构响应数据
          const { data } = res
          if (data.code === 200) {
            // 提示成功
            this.$notify({
              title: '已读操作',
              message: data.msg,
              type: 'success',
              duration: 1500,
            })
            // 重新查询消息列表
            this.queryMessageList()
          }
        })
        .catch(error => {
          console.error('查询消息异常:', error)
        })
    },
    /**
     * 查询消息列表
     */
    queryMessageList() {
      // 发起请求
      this.$axios
        .post(`/message/queryByUser`, {})
        .then(res => {
          // 解构响应数据
          const { data } = res
          if (data.code === 200) {
            // 保存消息列表
            this.messageList = data.data
          }
        })
        .catch(error => {
          console.error('查询消息异常:', error)
        })
    },
  },
}
</script>
<style scoped lang="scss">
.page-wrapper {
  max-width: 1000px;
  margin: 0 auto;
  padding: 40px 20px;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', Arial, sans-serif;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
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

  .btn-clear {
    display: flex;
    align-items: center;
    gap: 6px;
    background: #fff;
    border: 1px solid #eee;
    padding: 8px 20px;
    border-radius: 100px;
    cursor: pointer;
    font-size: 14px;
    color: #666;
    transition: all 0.3s;

    &:hover {
      background: #f9f9f9;
      color: #333;
      border-color: #ddd;
    }

    i {
      font-size: 16px;
    }
  }
}

.message-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  display: flex;
  align-items: flex-start;
  gap: 20px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.03);
  position: relative;
  overflow: hidden;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  }

  /* 已读样式 */
  &.is-read {
    background: #fafafa;
    .icon-box {
      background: #eee;
      color: #bbb;
    }
    .message-text {
      color: #888;
    }
  }

  /* 未读样式 */
  &:not(.is-read) {
    border-left: 4px solid #ffda44;
    .icon-box {
      background: #fff9c4;
      color: #f57f17;
    }
    .message-text {
      color: #333;
      font-weight: 600;
    }
  }

  .icon-box {
    width: 48px;
    height: 48px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    font-size: 20px;
    transition: all 0.3s;
  }

  .content-box {
    flex: 1;

    .message-text {
      font-size: 16px;
      line-height: 1.6;
      margin-bottom: 8px;
    }

    .message-time {
      font-size: 13px;
      color: #999;
    }
  }
}
</style>
