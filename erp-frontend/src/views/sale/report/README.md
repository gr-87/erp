# 销售报表模块

## 📊 功能说明

销售报表模块提供全方位的销售数据分析和可视化展示，帮助管理者快速了解销售业绩和趋势。

## 🎯 核心功能

### 1. 数据概览卡片
- **总销售额**：显示当前周期的总销售金额及环比增长率
- **订单数量**：统计已完成订单数及环比变化
- **平均客单价**：计算平均每单金额及趋势
- **整体毛利率**：展示销售毛利率及健康状态
- **退货率**：监控退货比例及预警

### 2. 销售趋势分析
- 支持按日/周/月查看销售趋势
- 双轴图表展示销售额和订单数
- 折线图+柱状图组合展示

### 3. 销售构成分析
- 按商品分类统计销售占比
- 按客户类型统计销售占比
- 环形饼图可视化展示

### 4. 商品销售排行 TOP10
- 支持按销售金额或销售数量排序
- 横向柱状图展示排名
- 显示商品名称、销售额、销售数量

### 5. 客户销售排行 TOP10
- 按销售金额排序
- 显示客户名称、销售额、订单数
- 横向柱状图展示

### 6. 销售员业绩统计
- 展示各销售员的销售额和订单数
- 柱状图+折线图组合展示
- 支持业绩对比

### 7. 订单状态分布
- 统计各状态订单数量
- 环形图展示占比
- 包含：待审核、已审核、部分发货、已发货、已完成、已关闭

## 🔧 技术实现

### 前端技术栈
- **Vue 3** + **TypeScript**
- **Element Plus** - UI组件库
- **ECharts** - 数据可视化图表库
- **Axios** - HTTP请求

### 文件结构
```
erp-frontend/src/
├── api/sale/
│   └── report.ts              # 销售报表API接口
├── views/sale/report/
│   ├── index.vue              # 销售报表主视图
│   └── README.md              # 本文档
└── types/sale.ts              # 类型定义（需扩展）
```

## 📡 API接口说明

### 1. 获取销售概览统计
```typescript
GET /api/v1/sale/report/overview
参数：startDate, endDate
返回：SaleOverviewVO
```

### 2. 获取销售趋势
```typescript
GET /api/v1/sale/report/trend
参数：startDate, endDate, type(day/week/month)
返回：SaleTrendVO[]
```

### 3. 获取销售构成分析
```typescript
GET /api/v1/sale/report/composition
参数：startDate, endDate, type(category/customer)
返回：SaleCompositionVO[]
```

### 4. 获取商品销售排行
```typescript
GET /api/v1/sale/report/goods-ranking
参数：startDate, endDate, limit, orderBy(amount/qty)
返回：GoodsRankingVO[]
```

### 5. 获取客户销售排行
```typescript
GET /api/v1/sale/report/customer-ranking
参数：startDate, endDate, limit
返回：CustomerRankingVO[]
```

### 6. 获取销售员业绩统计
```typescript
GET /api/v1/sale/report/salesman-performance
参数：startDate, endDate
返回：SalesmanPerformanceVO[]
```

### 7. 获取订单状态分布
```typescript
GET /api/v1/sale/report/order-status
参数：startDate, endDate
返回：OrderStatusVO[]
```

## 🚀 使用说明

### 1. 时间筛选
- 支持快捷选择：今日、本周、本月、本季度、本年
- 支持自定义时间范围
- 切换时间后自动刷新数据

### 2. 图表交互
- 鼠标悬停查看详细数据
- 支持图例点击显示/隐藏数据系列
- 响应式设计，自动适配屏幕大小

### 3. 数据刷新
- 点击刷新按钮手动刷新数据
- 切换时间范围自动刷新
- 切换图表类型自动刷新

### 4. 导出功能
- 点击"导出报表"按钮
- 支持导出为Excel或PDF（待实现）

## ⚠️ 注意事项

### 后端接口开发状态
✅ 后端接口已完成开发！包括：

1. **Controller**: `SaleReportController.java`
   - 路径：`erp-backend/erp-modules/erp-sale/src/main/java/com/erp/sale/controller/`
   - 提供7个RESTful API接口

2. **Service**: `ISaleReportService.java` 和 `SaleReportServiceImpl.java`
   - 路径：`erp-backend/erp-modules/erp-sale/src/main/java/com/erp/sale/service/`
   - 实现了所有业务逻辑和数据统计

3. **Mapper**: `SaleReportMapper.java`
   - 路径：`erp-backend/erp-modules/erp-sale/src/main/java/com/erp/sale/mapper/`
   - 用于复杂的统计查询（预留扩展）

4. **VO类**: 所有VO类已在 `domain/vo/` 目录下创建完成

### 权限配置
需要执行SQL脚本配置权限：
- 文件：`docs/sql/23_sale_report_permission.sql`
- 权限码：`sale:report:view` - 查看销售报表

### 数据说明
- 销售订单状态 >= 2（已审核）的订单才会被统计
- 退货单状态 = 1（已确认）的退货才会被统计
- 环比数据基于相同时间跨度的上一周期计算
- 毛利率基于订单明细中的成本价计算

### 性能优化建议
1. 大数据量时使用分页或限制查询范围
2. 考虑使用Redis缓存热点数据
3. 创建统计汇总表，定时任务更新
4. 在关键字段上建立索引

## 📝 待完成功能

- [x] 后端接口开发 ✅
- [x] 所有VO类创建 ✅
- [x] Service业务逻辑实现 ✅
- [x] Controller接口实现 ✅
- [ ] 导出Excel功能
- [ ] 导出PDF功能
- [ ] 自动刷新功能（可配置间隔）
- [ ] 数据钻取功能（点击图表查看明细）
- [ ] 更多维度的数据分析
- [ ] 关联用户表获取销售员真实姓名
- [ ] 关联商品分类表进行分类统计

## 🔗 相关文档

- [销售订单管理](../order/README.md)
- [销售发货管理](../delivery/README.md)
- [ECharts官方文档](https://echarts.apache.org/zh/index.html)
- [Element Plus文档](https://element-plus.org/zh-CN/)
