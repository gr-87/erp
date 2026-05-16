# 智能轻量化 ERP 系统

一个基于 React + TypeScript 构建的现代化企业资源计划（ERP）系统，集成 AI 智能助手，提供全面的企业管理功能。

## ✨ 功能特性

### 核心模块
- **工作台** - 数据概览与快捷入口
- **系统管理** - 用户、角色、菜单、部门、日志管理
- **基础资料** - 商品、供应商、客户、仓库、计量单位管理
- **采购管理** - 采购申请、订单、入库、退货、报表
- **销售管理** - 报价、订单、发货、退货、报表
- **零售管理** - 收银台（POS）、退货、交班、报表
- **库存管理** - 库存查询、盘点、调拨、流水
- **财务管理** - 应付/应收账款、费用管理、财务报表

### 特色功能
- 🤖 集成 Gemini AI 智能助手
- 📊 丰富的数据可视化报表（Recharts）
- 🎨 现代化响应式 UI 设计
- 🔐 完善的权限管理体系

## 🛠️ 技术栈

- **前端框架**: React 19 + TypeScript
- **构建工具**: Vite 6
- **路由**: React Router DOM 7
- **图表**: Recharts
- **AI 集成**: Google Gemini API

## 🚀 快速开始

### 环境要求
- Node.js 18+
- npm 或 yarn

### 安装依赖
```bash
npm install
```

### 配置环境变量
在项目根目录创建 `.env.local` 文件，配置 Gemini API 密钥：
```
GEMINI_API_KEY=your_api_key_here
```

### 启动开发服务器
```bash
npm run dev
```

### 构建生产版本
```bash
npm run build
```

### 预览生产版本
```bash
npm run preview
```

## 📁 项目结构

```
├── components/          # 公共组件
│   ├── AIChatDrawer.tsx    # AI 聊天抽屉
│   ├── Header.tsx          # 顶部导航
│   └── Sidebar.tsx         # 侧边栏菜单
├── views/               # 页面视图
│   ├── base/               # 基础资料模块
│   ├── finance/            # 财务管理模块
│   ├── pos/                # 零售管理模块
│   ├── purchase/           # 采购管理模块
│   ├── sale/               # 销售管理模块
│   ├── system/             # 系统管理模块
│   └── wms/                # 库存管理模块
├── services/            # 服务层
│   └── geminiService.ts    # Gemini AI 服务
├── App.tsx              # 应用入口
├── types.ts             # 类型定义
└── constants.tsx        # 常量配置
```

## 📝 默认账户

- 用户名: `admin`
- 角色: 超级管理员

## 📄 License

MIT
