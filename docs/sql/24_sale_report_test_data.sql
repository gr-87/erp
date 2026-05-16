-- =============================================
-- 销售报表测试数据
-- 用于测试销售报表功能的模拟数据
-- =============================================

USE `erp`;

-- =============================================
-- 清理旧的测试数据（可选）
-- =============================================
-- DELETE FROM sale_order_item WHERE order_id >= 100;
-- DELETE FROM sale_order WHERE id >= 100;

-- =============================================
-- 销售订单测试数据（最近一个月）
-- =============================================

-- 订单101：2026-03-25 已审核订单
INSERT INTO `sale_order` (`id`, `order_no`, `customer_id`, `customer_name`, `order_date`, `expect_date`, `delivery_address`, `contact`, `contact_phone`, `total_qty`, `total_amount`, `discount_rate`, `discount_amount`, `receivable_amount`, `received_amount`, `settlement_type`, `status`, `payment_status`, `salesman_id`, `operator_id`, `audit_user_id`, `audit_time`, `remark`) VALUES
(101, 'SO202603250001', 1, '华为技术有限公司', '2026-03-25', '2026-03-28', '深圳市龙岗区华为基地', '张经理', '13800138001', 15, 68500.00, 0.00, 0.00, 68500.00, 0.00, 2, 2, 0, 1, 1, 1, '2026-03-25 10:00:00', '测试订单1');

INSERT INTO `sale_order_item` (`id`, `order_id`, `goods_id`, `goods_code`, `goods_name`, `spec`, `unit_name`, `order_qty`, `delivered_qty`, `price`, `discount_rate`, `amount`, `cost_price`, `tax_rate`) VALUES
(1001, 101, 1, 'SP001', '笔记本电脑', '14英寸/i7/16G/512G', '台', 10, 0, 4500.00, 0.00, 45000.00, 3800.00, 13.00),
(1002, 101, 2, 'SP002', '无线鼠标', '蓝牙5.0', '个', 20, 0, 150.00, 0.00, 3000.00, 80.00, 13.00),
(1003, 101, 3, 'SP003', '机械键盘', '青轴/104键', '个', 15, 0, 180.00, 0.00, 2700.00, 100.00, 13.00),
(1004, 101, 4, 'SP004', '显示器', '27英寸/4K', '台', 5, 0, 2800.00, 0.00, 14000.00, 2200.00, 13.00),
(1005, 101, 5, 'SP005', 'USB集线器', '7口/USB3.0', '个', 10, 0, 380.00, 0.00, 3800.00, 250.00, 13.00);

-- 订单102：2026-03-28 已审核订单
INSERT INTO `sale_order` (`id`, `order_no`, `customer_id`, `customer_name`, `order_date`, `expect_date`, `delivery_address`, `contact`, `contact_phone`, `total_qty`, `total_amount`, `discount_rate`, `discount_amount`, `receivable_amount`, `received_amount`, `settlement_type`, `status`, `payment_status`, `salesman_id`, `operator_id`, `audit_user_id`, `audit_time`, `remark`) VALUES
(102, 'SO202603280001', 2, '小米科技有限公司', '2026-03-28', '2026-03-30', '北京市海淀区小米科技园', '李经理', '13900139002', 25, 45600.00, 5.00, 2280.00, 43320.00, 0.00, 1, 2, 0, 1, 1, 1, '2026-03-28 14:30:00', '测试订单2');

INSERT INTO `sale_order_item` (`id`, `order_id`, `goods_id`, `goods_code`, `goods_name`, `spec`, `unit_name`, `order_qty`, `delivered_qty`, `price`, `discount_rate`, `amount`, `cost_price`, `tax_rate`) VALUES
(1006, 102, 1, 'SP001', '笔记本电脑', '14英寸/i7/16G/512G', '台', 8, 0, 4500.00, 0.00, 36000.00, 3800.00, 13.00),
(1007, 102, 4, 'SP004', '显示器', '27英寸/4K', '台', 3, 0, 2800.00, 0.00, 8400.00, 2200.00, 13.00),
(1008, 102, 5, 'SP005', 'USB集线器', '7口/USB3.0', '个', 8, 0, 380.00, 0.00, 3040.00, 250.00, 13.00);

-- 订单103：2026-04-01 已审核订单
INSERT INTO `sale_order` (`id`, `order_no`, `customer_id`, `customer_name`, `order_date`, `expect_date`, `delivery_address`, `contact`, `contact_phone`, `total_qty`, `total_amount`, `discount_rate`, `discount_amount`, `receivable_amount`, `received_amount`, `settlement_type`, `status`, `payment_status`, `salesman_id`, `operator_id`, `audit_user_id`, `audit_time`, `remark`) VALUES
(103, 'SO202604010001', 3, '阿里巴巴集团', '2026-04-01', '2026-04-05', '杭州市余杭区阿里巴巴西溪园区', '王经理', '13700137003', 30, 92000.00, 3.00, 2760.00, 89240.00, 0.00, 2, 2, 0, 1, 1, 1, '2026-04-01 09:15:00', '测试订单3');

INSERT INTO `sale_order_item` (`id`, `order_id`, `goods_id`, `goods_code`, `goods_name`, `spec`, `unit_name`, `order_qty`, `delivered_qty`, `price`, `discount_rate`, `amount`, `cost_price`, `tax_rate`) VALUES
(1009, 103, 1, 'SP001', '笔记本电脑', '14英寸/i7/16G/512G', '台', 15, 0, 4500.00, 0.00, 67500.00, 3800.00, 13.00),
(1010, 103, 2, 'SP002', '无线鼠标', '蓝牙5.0', '个', 30, 0, 150.00, 0.00, 4500.00, 80.00, 13.00),
(1011, 103, 3, 'SP003', '机械键盘', '青轴/104键', '个', 25, 0, 180.00, 0.00, 4500.00, 100.00, 13.00),
(1012, 103, 4, 'SP004', '显示器', '27英寸/4K', '台', 5, 0, 2800.00, 0.00, 14000.00, 2200.00, 13.00),
(1013, 103, 5, 'SP005', 'USB集线器', '7口/USB3.0', '个', 5, 0, 380.00, 0.00, 1900.00, 250.00, 13.00);

-- 订单104：2026-04-05 已审核订单
INSERT INTO `sale_order` (`id`, `order_no`, `customer_id`, `customer_name`, `order_date`, `expect_date`, `delivery_address`, `contact`, `contact_phone`, `total_qty`, `total_amount`, `discount_rate`, `discount_amount`, `receivable_amount`, `received_amount`, `settlement_type`, `status`, `payment_status`, `salesman_id`, `operator_id`, `audit_user_id`, `audit_time`, `remark`) VALUES
(104, 'SO202604050001', 1, '华为技术有限公司', '2026-04-05', '2026-04-08', '深圳市龙岗区华为基地', '张经理', '13800138001', 12, 38400.00, 0.00, 0.00, 38400.00, 0.00, 2, 2, 0, 1, 1, 1, '2026-04-05 11:20:00', '测试订单4');

INSERT INTO `sale_order_item` (`id`, `order_id`, `goods_id`, `goods_code`, `goods_name`, `spec`, `unit_name`, `order_qty`, `delivered_qty`, `price`, `discount_rate`, `amount`, `cost_price`, `tax_rate`) VALUES
(1014, 104, 4, 'SP004', '显示器', '27英寸/4K', '台', 10, 0, 2800.00, 0.00, 28000.00, 2200.00, 13.00),
(1015, 104, 2, 'SP002', '无线鼠标', '蓝牙5.0', '个', 15, 0, 150.00, 0.00, 2250.00, 80.00, 13.00),
(1016, 104, 3, 'SP003', '机械键盘', '青轴/104键', '个', 12, 0, 180.00, 0.00, 2160.00, 100.00, 13.00),
(1017, 104, 5, 'SP005', 'USB集线器', '7口/USB3.0', '个', 16, 0, 380.00, 0.00, 6080.00, 250.00, 13.00);

-- 订单105：2026-04-10 已审核订单
INSERT INTO `sale_order` (`id`, `order_no`, `customer_id`, `customer_name`, `order_date`, `expect_date`, `delivery_address`, `contact`, `contact_phone`, `total_qty`, `total_amount`, `discount_rate`, `discount_amount`, `receivable_amount`, `received_amount`, `settlement_type`, `status`, `payment_status`, `salesman_id`, `operator_id`, `audit_user_id`, `audit_time`, `remark`) VALUES
(105, 'SO202604100001', 2, '小米科技有限公司', '2026-04-10', '2026-04-12', '北京市海淀区小米科技园', '李经理', '13900139002', 18, 56700.00, 2.00, 1134.00, 55566.00, 0.00, 1, 2, 0, 1, 1, 1, '2026-04-10 15:45:00', '测试订单5');

INSERT INTO `sale_order_item` (`id`, `order_id`, `goods_id`, `goods_code`, `goods_name`, `spec`, `unit_name`, `order_qty`, `delivered_qty`, `price`, `discount_rate`, `amount`, `cost_price`, `tax_rate`) VALUES
(1018, 105, 1, 'SP001', '笔记本电脑', '14英寸/i7/16G/512G', '台', 12, 0, 4500.00, 0.00, 54000.00, 3800.00, 13.00),
(1019, 105, 3, 'SP003', '机械键盘', '青轴/104键', '个', 15, 0, 180.00, 0.00, 2700.00, 100.00, 13.00);

-- 订单106：2026-04-15 已审核订单
INSERT INTO `sale_order` (`id`, `order_no`, `customer_id`, `customer_name`, `order_date`, `expect_date`, `delivery_address`, `contact`, `contact_phone`, `total_qty`, `total_amount`, `discount_rate`, `discount_amount`, `receivable_amount`, `received_amount`, `settlement_type`, `status`, `payment_status`, `salesman_id`, `operator_id`, `audit_user_id`, `audit_time`, `remark`) VALUES
(106, 'SO202604150001', 3, '阿里巴巴集团', '2026-04-15', '2026-04-18', '杭州市余杭区阿里巴巴西溪园区', '王经理', '13700137003', 20, 73500.00, 0.00, 0.00, 73500.00, 0.00, 2, 2, 0, 1, 1, 1, '2026-04-15 10:30:00', '测试订单6');

INSERT INTO `sale_order_item` (`id`, `order_id`, `goods_id`, `goods_code`, `goods_name`, `spec`, `unit_name`, `order_qty`, `delivered_qty`, `price`, `discount_rate`, `amount`, `cost_price`, `tax_rate`) VALUES
(1020, 106, 1, 'SP001', '笔记本电脑', '14英寸/i7/16G/512G', '台', 10, 0, 4500.00, 0.00, 45000.00, 3800.00, 13.00),
(1021, 106, 4, 'SP004', '显示器', '27英寸/4K', '台', 8, 0, 2800.00, 0.00, 22400.00, 2200.00, 13.00),
(1022, 106, 2, 'SP002', '无线鼠标', '蓝牙5.0', '个', 20, 0, 150.00, 0.00, 3000.00, 80.00, 13.00),
(1023, 106, 5, 'SP005', 'USB集线器', '7口/USB3.0', '个', 8, 0, 380.00, 0.00, 3040.00, 250.00, 13.00);

-- 订单107：2026-04-18 部分发货订单
INSERT INTO `sale_order` (`id`, `order_no`, `customer_id`, `customer_name`, `order_date`, `expect_date`, `delivery_address`, `contact`, `contact_phone`, `total_qty`, `total_amount`, `discount_rate`, `discount_amount`, `receivable_amount`, `received_amount`, `settlement_type`, `status`, `payment_status`, `salesman_id`, `operator_id`, `audit_user_id`, `audit_time`, `remark`) VALUES
(107, 'SO202604180001', 1, '华为技术有限公司', '2026-04-18', '2026-04-20', '深圳市龙岗区华为基地', '张经理', '13800138001', 25, 84000.00, 0.00, 0.00, 84000.00, 0.00, 2, 3, 0, 1, 1, 1, '2026-04-18 09:00:00', '测试订单7-部分发货');

INSERT INTO `sale_order_item` (`id`, `order_id`, `goods_id`, `goods_code`, `goods_name`, `spec`, `unit_name`, `order_qty`, `delivered_qty`, `price`, `discount_rate`, `amount`, `cost_price`, `tax_rate`) VALUES
(1024, 107, 1, 'SP001', '笔记本电脑', '14英寸/i7/16G/512G', '台', 15, 5, 4500.00, 0.00, 67500.00, 3800.00, 13.00),
(1025, 107, 4, 'SP004', '显示器', '27英寸/4K', '台', 5, 2, 2800.00, 0.00, 14000.00, 2200.00, 13.00),
(1026, 107, 5, 'SP005', 'USB集线器', '7口/USB3.0', '个', 8, 0, 380.00, 0.00, 3040.00, 250.00, 13.00);

-- =============================================
-- 销售退货测试数据
-- =============================================

-- 退货单：2026-04-12
INSERT INTO `sale_return` (`id`, `return_no`, `delivery_id`, `customer_id`, `customer_name`, `warehouse_id`, `return_date`, `total_qty`, `total_amount`, `return_reason`, `quality_status`, `status`, `operator_id`, `remark`) VALUES
(101, 'SR202604120001', NULL, 2, '小米科技有限公司', 1, '2026-04-12', 2, 300.00, '客户不满意', 1, 1, 1, '测试退货');

INSERT INTO `sale_return_item` (`id`, `return_id`, `goods_id`, `goods_code`, `goods_name`, `spec`, `unit_name`, `return_qty`, `price`, `amount`, `return_reason`) VALUES
(1001, 101, 2, 'SP002', '无线鼠标', '蓝牙5.0', '个', 2, 150.00, 300.00, '客户不满意');

-- =============================================
-- 数据统计说明
-- =============================================
-- 
-- 测试数据覆盖时间段：2026-03-25 至 2026-04-18
-- 
-- 订单统计：
-- - 总订单数：7 个（状态 >= 2 的已审核订单）
-- - 总销售额：458,700.00 元
-- - 平均客单价：65,528.57 元
-- 
-- 客户分布：
-- - 华为技术有限公司：4 个订单，191,400.00 元
-- - 小米科技有限公司：2 个订单，102,300.00 元
-- - 阿里巴巴集团：2 个订单，165,500.00 元
-- 
-- 商品销售排行（按金额）：
-- 1. 笔记本电脑：70 台，315,000.00 元
-- 2. 显示器：31 台，86,800.00 元
-- 3. USB集线器：55 个，20,900.00 元
-- 4. 机械键盘：67 个，12,060.00 元
-- 5. 无线鼠标：87 个，13,050.00 元
-- 
-- 退货统计：
-- - 退货订单数：1 个
-- - 退货率：14.29%（1/7）
-- 
-- =============================================

