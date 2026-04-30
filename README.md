# 校园二手交易系统 (Trading System)

一个基于 Spring Boot + Vue 的校园二手商品交易平台

## 🎯 项目简介

这是一款面向校园场景的二手交易系统，支持用户发布商品、浏览、搜索、购买、评论等功能，并提供完整的管理后台。

## 🛠 技术栈

### 后端
- **框架**: Spring Boot 2.2.4
- **数据库**: MyBatis + MySQL
- **认证**: JWT
- **其他**: Lombok, EasyExcel, FastJSON2

### 前端
- **框架**: Vue 2
- **UI组件**: Element UI
- **路由**: Vue Router
- **图表**: ECharts
- **富文本**: WangEditor
- **网络**: Axios

## 📁 项目结构

```
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/cn/xunyu/
│   │   ├── controller/     # 控制器 (11个)
│   │   ├── service/        # 业务逻辑
│   │   ├── mapper/         # 数据访问层
│   │   ├── pojo/           # 实体类
│   │   │   ├── entity/     # 数据实体
│   │   │   ├── dto/        # 数据传输对象
│   │   │   ├── vo/         # 视图对象
│   │   │   └── em/         # 枚举类
│   │   ├── aop/            # AOP切面 (日志、权限、分页)
│   │   ├── config/         # 配置类
│   │   ├── interceptor/    # JWT拦截器
│   │   ├── exception/      # 异常处理
│   │   └── utils/          # 工具类
│   └── src/main/resources/
│       └── mapper/          # MyBatis XML映射
│
└── frontend/               # Vue 前端
    ├── src/
    │   ├── views/
    │   │   ├── admin/      # 管理后台页面 (8个)
    │   │   ├── user/       # 用户端页面 (15个)
    │   │   ├── login/      # 登录
    │   │   └── register/   # 注册
    │   ├── components/     # 公共组件
    │   ├── router/         # 路由配置
    │   ├── utils/          # 工具函数
    │   └── assets/         # 静态资源
    └── public/
```

## ✨ 功能模块

### 用户端
| 模块 | 功能 |
|------|------|
| 用户模块 | 注册、登录、个人信息修改、头像上传 |
| 商品模块 | 发布商品、编辑商品、商品搜索、分类浏览 |
| 订单模块 | 下单、取消订单、退款申请、订单查询 |
| 收藏模块 | 收藏商品、我的收藏列表 |
| 足迹模块 | 浏览历史记录 |
| 评价模块 | 商品评论、查看评论 |
| 消息模块 | 系统通知、消息列表 |
| 地址管理 | 收货地址增删改查 |

### 管理后台
| 模块 | 功能 |
|------|------|
| 仪表盘 | 数据统计图表 |
| 用户管理 | 用户列表、禁用/启用、角色管理 |
| 商品管理 | 商品审核、上下架、删除 |
| 分类管理 | 商品分类增删改查 |
| 订单管理 | 订单查看、强制退款 |
| 评论管理 | 评论审核、删除 |
| 互动管理 | 点赞/收藏/足迹数据 |
| 消息管理 | 发送系统消息 |

## 🚀 快速开始

### 后端启动
1. 创建数据库 `trading_system`
2. 导入 `sql` 目录下的数据库脚本
3. 修改 `application.yml` 中的数据库配置
4. 运行 `mvn spring-boot:run`
5. 服务端口: `21090`

### 前端启动
```bash
cd frontend
npm install
npm run dev
```

## 📝 接口前缀
`/api/trading-system/v1.0`

## 🔐 角色说明
- `1`: 管理员
- `2`: 普通用户

## ⚙️ 环境要求
- JDK 8+
- MySQL 5.7+
- Node.js 14+
- Maven 3.6+