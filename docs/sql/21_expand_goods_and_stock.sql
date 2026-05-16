CREATE DATABASE IF NOT EXISTS `erp` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `erp`;

START TRANSACTION;

INSERT INTO base_category (parent_id, category_name, category_code, level, sort, status)
SELECT 0, '数码配件', 'DIGITAL', 1, COALESCE(MAX(sort), 0) + 1, 1
FROM base_category
WHERE NOT EXISTS (SELECT 1 FROM base_category WHERE category_code = 'DIGITAL');

INSERT INTO base_category (parent_id, category_name, category_code, level, sort, status)
SELECT p.id, '智能穿戴', 'ELEC-WEAR', 2, 4, 1
FROM base_category p
WHERE p.category_code = 'ELEC'
  AND NOT EXISTS (SELECT 1 FROM base_category WHERE category_code = 'ELEC-WEAR');

INSERT INTO base_category (parent_id, category_name, category_code, level, sort, status)
SELECT p.id, '音频设备', 'ELEC-AUDIO', 2, 5, 1
FROM base_category p
WHERE p.category_code = 'ELEC'
  AND NOT EXISTS (SELECT 1 FROM base_category WHERE category_code = 'ELEC-AUDIO');

INSERT INTO base_category (parent_id, category_name, category_code, level, sort, status)
SELECT p.id, '办公设备', 'OFFICE-DEVICE', 2, 3, 1
FROM base_category p
WHERE p.category_code = 'OFFICE'
  AND NOT EXISTS (SELECT 1 FROM base_category WHERE category_code = 'OFFICE-DEVICE');

INSERT INTO base_category (parent_id, category_name, category_code, level, sort, status)
SELECT p.id, '纸品', 'OFFICE-PAPER', 2, 4, 1
FROM base_category p
WHERE p.category_code = 'OFFICE'
  AND NOT EXISTS (SELECT 1 FROM base_category WHERE category_code = 'OFFICE-PAPER');

INSERT INTO base_category (parent_id, category_name, category_code, level, sort, status)
SELECT p.id, '乳品', 'FOOD-DAIRY', 2, 3, 1
FROM base_category p
WHERE p.category_code = 'FOOD'
  AND NOT EXISTS (SELECT 1 FROM base_category WHERE category_code = 'FOOD-DAIRY');

INSERT INTO base_goods (category_id, goods_code, goods_name, spec, unit_id, cost_price, sale_price, min_price, safe_stock, max_stock, status)
SELECT c.id, 'SP101', '华为 Mate 60 Pro', '12GB+512GB', u.id, 5600.00, 6999.00, 6600.00, 8, 200, 1
FROM base_category c, base_unit u
WHERE c.category_code = 'ELEC-PHONE' AND u.unit_name = '台'
  AND NOT EXISTS (SELECT 1 FROM base_goods WHERE goods_code = 'SP101');

INSERT INTO base_goods (category_id, goods_code, goods_name, spec, unit_id, cost_price, sale_price, min_price, safe_stock, max_stock, status)
SELECT c.id, 'SP102', '小米 14 Ultra', '16GB+512GB', u.id, 4900.00, 6499.00, 6200.00, 8, 200, 1
FROM base_category c, base_unit u
WHERE c.category_code = 'ELEC-PHONE' AND u.unit_name = '台'
  AND NOT EXISTS (SELECT 1 FROM base_goods WHERE goods_code = 'SP102');

INSERT INTO base_goods (category_id, goods_code, goods_name, spec, unit_id, cost_price, sale_price, min_price, safe_stock, max_stock, status)
SELECT c.id, 'SP103', '联想拯救者 Y9000P', 'i9/32G/1T', u.id, 7800.00, 9999.00, 9500.00, 5, 100, 1
FROM base_category c, base_unit u
WHERE c.category_code = 'ELEC-PC' AND u.unit_name = '台'
  AND NOT EXISTS (SELECT 1 FROM base_goods WHERE goods_code = 'SP103');

INSERT INTO base_goods (category_id, goods_code, goods_name, spec, unit_id, cost_price, sale_price, min_price, safe_stock, max_stock, status)
SELECT c.id, 'SP104', '华硕天选 5 Pro', 'R9/32G/1T', u.id, 7200.00, 9199.00, 8800.00, 5, 100, 1
FROM base_category c, base_unit u
WHERE c.category_code = 'ELEC-PC' AND u.unit_name = '台'
  AND NOT EXISTS (SELECT 1 FROM base_goods WHERE goods_code = 'SP104');

INSERT INTO base_goods (category_id, goods_code, goods_name, spec, unit_id, cost_price, sale_price, min_price, safe_stock, max_stock, status)
SELECT c.id, 'SP105', 'iPad Air M2', '11英寸 256GB', u.id, 3600.00, 4799.00, 4500.00, 6, 120, 1
FROM base_category c, base_unit u
WHERE c.category_code = 'ELEC-PAD' AND u.unit_name = '台'
  AND NOT EXISTS (SELECT 1 FROM base_goods WHERE goods_code = 'SP105');

INSERT INTO base_goods (category_id, goods_code, goods_name, spec, unit_id, cost_price, sale_price, min_price, safe_stock, max_stock, status)
SELECT c.id, 'SP106', 'AirPods Pro 2', 'USB-C 充电盒', u.id, 1250.00, 1899.00, 1700.00, 15, 300, 1
FROM base_category c, base_unit u
WHERE c.category_code = 'ELEC-AUDIO' AND u.unit_name = '个'
  AND NOT EXISTS (SELECT 1 FROM base_goods WHERE goods_code = 'SP106');

INSERT INTO base_goods (category_id, goods_code, goods_name, spec, unit_id, cost_price, sale_price, min_price, safe_stock, max_stock, status)
SELECT c.id, 'SP107', '罗技 MX Master 3S', '无线蓝牙鼠标', u.id, 420.00, 699.00, 629.00, 20, 500, 1
FROM base_category c, base_unit u
WHERE c.category_code = 'OFFICE-DEVICE' AND u.unit_name = '个'
  AND NOT EXISTS (SELECT 1 FROM base_goods WHERE goods_code = 'SP107');

INSERT INTO base_goods (category_id, goods_code, goods_name, spec, unit_id, cost_price, sale_price, min_price, safe_stock, max_stock, status)
SELECT c.id, 'SP108', '佳能 A4 打印纸', '70g 500张', u.id, 18.00, 25.00, 22.00, 80, 3000, 1
FROM base_category c, base_unit u
WHERE c.category_code = 'OFFICE-PAPER' AND u.unit_name = '包'
  AND NOT EXISTS (SELECT 1 FROM base_goods WHERE goods_code = 'SP108');

INSERT INTO base_goods (category_id, goods_code, goods_name, spec, unit_id, cost_price, sale_price, min_price, safe_stock, max_stock, status)
SELECT c.id, 'SP109', '晨光中性笔', '0.5mm 黑色 12支', u.id, 14.00, 22.00, 20.00, 100, 5000, 1
FROM base_category c, base_unit u
WHERE c.category_code = 'OFFICE-STATIONERY' AND u.unit_name = '盒'
  AND NOT EXISTS (SELECT 1 FROM base_goods WHERE goods_code = 'SP109');

INSERT INTO base_goods (category_id, goods_code, goods_name, spec, unit_id, cost_price, sale_price, min_price, safe_stock, max_stock, status)
SELECT c.id, 'SP110', '农夫山泉', '550ml*24瓶', u.id, 28.00, 39.90, 35.00, 60, 2000, 1
FROM base_category c, base_unit u
WHERE c.category_code = 'FOOD-DRINK' AND u.unit_name = '箱'
  AND NOT EXISTS (SELECT 1 FROM base_goods WHERE goods_code = 'SP110');

INSERT INTO base_goods (category_id, goods_code, goods_name, spec, unit_id, cost_price, sale_price, min_price, safe_stock, max_stock, status)
SELECT c.id, 'SP111', '三只松鼠每日坚果', '750g 礼盒', u.id, 48.00, 69.90, 62.00, 50, 1000, 1
FROM base_category c, base_unit u
WHERE c.category_code = 'FOOD-SNACK' AND u.unit_name = '盒'
  AND NOT EXISTS (SELECT 1 FROM base_goods WHERE goods_code = 'SP111');

INSERT INTO base_goods (category_id, goods_code, goods_name, spec, unit_id, cost_price, sale_price, min_price, safe_stock, max_stock, status)
SELECT c.id, 'SP112', '特仑苏纯牛奶', '250ml*24盒', u.id, 52.00, 72.00, 68.00, 50, 1200, 1
FROM base_category c, base_unit u
WHERE c.category_code = 'FOOD-DAIRY' AND u.unit_name = '箱'
  AND NOT EXISTS (SELECT 1 FROM base_goods WHERE goods_code = 'SP112');

INSERT INTO base_goods_barcode (goods_id, barcode, is_default)
SELECT g.id, CONCAT('69770000', RIGHT(g.goods_code, 4)), 1
FROM base_goods g
WHERE g.goods_code IN ('SP101','SP102','SP103','SP104','SP105','SP106','SP107','SP108','SP109','SP110','SP111','SP112')
  AND NOT EXISTS (
    SELECT 1 FROM base_goods_barcode b WHERE b.goods_id = g.id AND b.is_default = 1
  );

INSERT INTO wms_stock (warehouse_id, goods_id, goods_code, goods_name, stock_qty, lock_qty, available_qty, cost_price, cost_amount)
SELECT 1, g.id, g.goods_code, g.goods_name,
       CASE g.goods_code
         WHEN 'SP101' THEN 50 WHEN 'SP102' THEN 45 WHEN 'SP103' THEN 30 WHEN 'SP104' THEN 28
         WHEN 'SP105' THEN 36 WHEN 'SP106' THEN 80 WHEN 'SP107' THEN 120 WHEN 'SP108' THEN 300
         WHEN 'SP109' THEN 260 WHEN 'SP110' THEN 180 WHEN 'SP111' THEN 150 WHEN 'SP112' THEN 140
       END,
       0,
       CASE g.goods_code
         WHEN 'SP101' THEN 50 WHEN 'SP102' THEN 45 WHEN 'SP103' THEN 30 WHEN 'SP104' THEN 28
         WHEN 'SP105' THEN 36 WHEN 'SP106' THEN 80 WHEN 'SP107' THEN 120 WHEN 'SP108' THEN 300
         WHEN 'SP109' THEN 260 WHEN 'SP110' THEN 180 WHEN 'SP111' THEN 150 WHEN 'SP112' THEN 140
       END,
       g.cost_price,
       g.cost_price * CASE g.goods_code
         WHEN 'SP101' THEN 50 WHEN 'SP102' THEN 45 WHEN 'SP103' THEN 30 WHEN 'SP104' THEN 28
         WHEN 'SP105' THEN 36 WHEN 'SP106' THEN 80 WHEN 'SP107' THEN 120 WHEN 'SP108' THEN 300
         WHEN 'SP109' THEN 260 WHEN 'SP110' THEN 180 WHEN 'SP111' THEN 150 WHEN 'SP112' THEN 140
       END
FROM base_goods g
WHERE g.goods_code IN ('SP101','SP102','SP103','SP104','SP105','SP106','SP107','SP108','SP109','SP110','SP111','SP112')
  AND NOT EXISTS (
    SELECT 1 FROM wms_stock s WHERE s.warehouse_id = 1 AND s.goods_id = g.id
  );

INSERT INTO wms_stock (warehouse_id, goods_id, goods_code, goods_name, stock_qty, lock_qty, available_qty, cost_price, cost_amount)
SELECT 2, g.id, g.goods_code, g.goods_name,
       CASE g.goods_code
         WHEN 'SP101' THEN 20 WHEN 'SP102' THEN 18 WHEN 'SP103' THEN 12 WHEN 'SP104' THEN 10
         WHEN 'SP105' THEN 15 WHEN 'SP106' THEN 35 WHEN 'SP107' THEN 40 WHEN 'SP108' THEN 90
         WHEN 'SP109' THEN 80 WHEN 'SP110' THEN 70 WHEN 'SP111' THEN 55 WHEN 'SP112' THEN 50
       END,
       0,
       CASE g.goods_code
         WHEN 'SP101' THEN 20 WHEN 'SP102' THEN 18 WHEN 'SP103' THEN 12 WHEN 'SP104' THEN 10
         WHEN 'SP105' THEN 15 WHEN 'SP106' THEN 35 WHEN 'SP107' THEN 40 WHEN 'SP108' THEN 90
         WHEN 'SP109' THEN 80 WHEN 'SP110' THEN 70 WHEN 'SP111' THEN 55 WHEN 'SP112' THEN 50
       END,
       g.cost_price,
       g.cost_price * CASE g.goods_code
         WHEN 'SP101' THEN 20 WHEN 'SP102' THEN 18 WHEN 'SP103' THEN 12 WHEN 'SP104' THEN 10
         WHEN 'SP105' THEN 15 WHEN 'SP106' THEN 35 WHEN 'SP107' THEN 40 WHEN 'SP108' THEN 90
         WHEN 'SP109' THEN 80 WHEN 'SP110' THEN 70 WHEN 'SP111' THEN 55 WHEN 'SP112' THEN 50
       END
FROM base_goods g
WHERE g.goods_code IN ('SP101','SP102','SP103','SP104','SP105','SP106','SP107','SP108','SP109','SP110','SP111','SP112')
  AND NOT EXISTS (
    SELECT 1 FROM wms_stock s WHERE s.warehouse_id = 2 AND s.goods_id = g.id
  );

COMMIT;
