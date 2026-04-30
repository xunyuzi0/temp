<template>
  <div class="dashboard-container">
    <!-- 顶部欢迎横幅 -->
    <div class="welcome-banner">
      <div class="text-content">
        <h2 class="greeting">欢迎回来，管理员</h2>
        <p class="sub-text">
          这里是康养产品交易平台的数据驾驶舱，实时监控平台运营状态。
        </p>
      </div>
      <div class="banner-decoration">
        <i class="el-icon-data-line"></i>
      </div>
    </div>

    <!-- 核心指标卡片区 -->
    <div class="stats-grid" v-loading="loadingStats">
      <div
        class="stat-card"
        v-for="(item, index) in staticData"
        :key="index"
        @mouseenter="hoverIndex = index"
        @mouseleave="hoverIndex = -1"
      >
        <div class="stat-icon-wrapper" :style="{ background: item.bgColor }">
          <i :class="item.icon" :style="{ color: item.color }"></i>
        </div>
        <div class="stat-info">
          <div class="stat-label">{{ item.name }}</div>
          <div class="stat-value">
            <!-- 数字滚动效果占位，这里直接显示数值 -->
            {{ item.count }}
          </div>
        </div>
        <!-- 装饰背景 -->
        <div class="card-bg-shape"></div>
      </div>
    </div>

    <!-- 图表分析区 -->
    <div class="chart-section">
      <div class="chart-card">
        <div class="chart-header">
          <div class="header-title">
            <i class="el-icon-s-data"></i>
            <span>商品上架趋势分析</span>
          </div>
          <div class="header-actions">
            <el-radio-group
              v-model="chartDay"
              size="small"
              @change="handleDayChange"
              fill="#ffda44"
              text-color="#333"
            >
              <el-radio-button :label="7">近7天</el-radio-button>
              <el-radio-button :label="15">近15天</el-radio-button>
              <el-radio-button :label="30">近30天</el-radio-button>
            </el-radio-group>
          </div>
        </div>
        <div class="chart-body" ref="trendChart" v-loading="loadingChart"></div>
      </div>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  data() {
    return {
      loadingStats: false,
      loadingChart: false,
      hoverIndex: -1,
      // 静态统计数据
      staticData: [],
      // 图表查询天数
      chartDay: 7,
      // ECharts 实例
      myChart: null,
      // 图标与颜色映射配置
      configMap: {
        用户数: {
          icon: 'el-icon-user-solid',
          color: '#409EFF',
          bgColor: 'rgba(64, 158, 255, 0.1)',
        },
        收录商品: {
          icon: 'el-icon-s-goods',
          color: '#ffda44',
          bgColor: 'rgba(255, 218, 68, 0.1)',
        },
        订单数: {
          icon: 'el-icon-s-order',
          color: '#E6A23C',
          bgColor: 'rgba(230, 162, 60, 0.1)',
        },
        消息通知: {
          icon: 'el-icon-message-solid',
          color: '#F56C6C',
          bgColor: 'rgba(245, 108, 108, 0.1)',
        },
        互动数据: {
          icon: 'el-icon-share',
          color: '#909399',
          bgColor: 'rgba(144, 147, 153, 0.1)',
        },
        商品评论: {
          icon: 'el-icon-s-comment',
          color: '#ffda44',
          bgColor: 'rgba(255, 218, 68, 0.1)',
        },
      },
    }
  },
  created() {
    this.fetchStaticCount()
  },
  mounted() {
    this.initChart()
    this.fetchProductShelvesInfo()
    // 监听窗口大小变化，自适应图表
    window.addEventListener('resize', this.resizeChart)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeChart)
    if (this.myChart) {
      this.myChart.dispose()
    }
  },
  methods: {
    /**
     * 获取基础统计数据
     */
    async fetchStaticCount() {
      this.loadingStats = true
      try {
        const res = await this.$axios.get('/dashboard/staticCount')
        if (res.data.code === 200) {
          // 处理数据，添加图标和颜色配置
          this.staticData = res.data.data.map(item => {
            const config = this.configMap[item.name] || {
              icon: 'el-icon-data-line',
              color: '#333',
              bgColor: '#f0f0f0',
            }
            return {
              ...item,
              ...config,
            }
          })
        }
      } catch (error) {
        console.error('获取统计数据失败:', error)
      } finally {
        this.loadingStats = false
      }
    },

    /**
     * 获取商品上架趋势数据
     */
    async fetchProductShelvesInfo() {
      this.loadingChart = true
      try {
        const res = await this.$axios.get(
          `/dashboard/productShelvesInfo/${this.chartDay}`,
        )
        if (res.data.code === 200) {
          const data = res.data.data
          this.updateChart(data)
        }
      } catch (error) {
        console.error('获取图表数据失败:', error)
      } finally {
        this.loadingChart = false
      }
    },

    /**
     * 切换天数
     */
    handleDayChange() {
      this.fetchProductShelvesInfo()
    },

    /**
     * 初始化图表
     */
    initChart() {
      this.myChart = echarts.init(this.$refs.trendChart)
    },

    /**
     * 更新图表数据
     */
    updateChart(data) {
      const xData = data.map(item => item.name) // 日期
      const yData = data.map(item => item.count) // 数量

      const option = {
        tooltip: {
          trigger: 'axis',
          backgroundColor: 'rgba(255, 255, 255, 0.9)',
          borderColor: '#eee',
          borderWidth: 1,
          textStyle: { color: '#333' },
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true,
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: xData,
          axisLine: { lineStyle: { color: '#ccc' } },
          axisLabel: { color: '#666' },
        },
        yAxis: {
          type: 'value',
          splitLine: { lineStyle: { type: 'dashed', color: '#eee' } },
          axisLine: { show: false },
        },
        series: [
          {
            name: '上架数量',
            type: 'line',
            smooth: true,
            symbol: 'circle',
            symbolSize: 8,
            itemStyle: {
              color: '#ffda44',
              borderColor: '#fff',
              borderWidth: 2,
            },
            lineStyle: {
              width: 3,
              color: '#ffda44',
            },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(255, 218, 68, 0.4)' },
                { offset: 1, color: 'rgba(255, 218, 68, 0.01)' },
              ]),
            },
            data: yData,
          },
        ],
      }
      this.myChart.setOption(option)
    },

    resizeChart() {
      if (this.myChart) {
        this.myChart.resize()
      }
    },
  },
}
</script>

<style scoped lang="scss">
.dashboard-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

/* 欢迎横幅 */
.welcome-banner {
  background: linear-gradient(135deg, #ffde5b 0%, #ffcb2f 100%);
  border-radius: 16px;
  padding: 32px 40px;
  color: #333;
  position: relative;
  overflow: hidden;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);

  .text-content {
    position: relative;
    z-index: 2;
    .greeting {
      font-size: 26px;
      font-weight: 700;
      margin-bottom: 8px;
      letter-spacing: 0.5px;
    }
    .sub-text {
      font-size: 14px;
      opacity: 0.8;
      font-weight: 300;
    }
  }

  .banner-decoration {
    position: absolute;
    right: 40px;
    top: 50%;
    transform: translateY(-50%);
    font-size: 120px;
    color: rgba(255, 255, 255, 0.3);
    z-index: 1;
    pointer-events: none;
  }
}

/* 核心指标网格 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 20px;
}

/* 核心指标卡片 */
.stat-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  position: relative;
  overflow: hidden; /* Hide any overflowing elements */
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid #f0f2f5;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.02);

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 12px 24px rgba(0, 0, 0, 0.08);
    border-color: #e4e7ed;
  }

  .stat-icon-wrapper {
    width: 56px;
    height: 56px;
    border-radius: 16px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24px;
    color: #fff;
    transition: transform 0.3s;
  }

  &:hover .stat-icon-wrapper {
    transform: scale(1.1) rotate(5deg);
  }

  .stat-info {
    flex: 1;
    z-index: 2;
    .stat-label {
      font-size: 13px;
      color: #777;
      margin-bottom: 4px;
    }
    .stat-value {
      font-size: 24px;
      font-weight: 700;
      color: #303133;
      font-family: 'DIN Alternate', sans-serif;
    }
  }

  .card-bg-shape {
    position: absolute;
    right: -20px;
    top: -20px;
    width: 100px;
    height: 100px;
    background: linear-gradient(
      135deg,
      rgba(255, 255, 255, 0) 0%,
      rgba(0, 0, 0, 0.02) 100%
    );
    border-radius: 50%;
    z-index: 1;
  }
}

/* 图表区域 */
.chart-section {
  .chart-card {
    background: #fff;
    border-radius: 16px;
    padding: 24px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.03);
    border: 1px solid #f0f2f5;

    .chart-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 24px;

      .header-title {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 18px;
        font-weight: 700;
        color: #555;

        i {
          color: #ffda44;
        }
      }
    }

    .chart-body {
      height: 400px;
      width: 100%;
    }
  }
}

/* 深度定制 Element UI */
::v-deep .el-radio-button__inner {
  border: 1px solid transparent !important;
  background: #f5f7fa;
  margin: 0 2px;
  border-radius: 6px !important;
  padding: 8px 16px;
  font-size: 12px;
  box-shadow: none !important;
  color: #777;
}

::v-deep .el-radio-button__inner:hover {
  color: #ffda44 !important;
}

::v-deep .el-radio-button__orig-radio:checked + .el-radio-button__inner {
  background-color: #ffda44 !important;
  border-color: #ffda44 !important;
  color: #333 !important;
  font-weight: 600;
  box-shadow: none !important;
}
</style>
