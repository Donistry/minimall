-- ============================================
-- MiniMall 测试数据
-- ============================================
USE minimall;

-- 分类（10 个）
INSERT INTO categories (id, name, sort_order) VALUES
(1,'手机数码',10),(2,'电脑办公',20),(3,'家用电器',30),
(4,'服饰鞋包',40),(5,'食品饮料',50),(6,'美妆护肤',60),
(7,'图书文具',70),(8,'运动户外',80),(9,'家居家装',90),(10,'母婴玩具',100);

-- 用户（10 个，密码统一 BCrypt 加密的 "123456"，后面在 Java 里生成替换）
INSERT INTO users (id, username, password, nickname, phone, role) VALUES
(1,'admin','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','管理员','13800000001','ADMIN'),
(2,'seller01','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','数码优选','13800000002','SELLER'),
(3,'seller02','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','潮流服饰','13800000003','SELLER'),
(4,'buyer01','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','张三','13800000004','BUYER'),
(5,'buyer02','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','李四','13800000005','BUYER'),
(6,'buyer03','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','王五','13800000006','BUYER'),
(7,'buyer04','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','赵六','13800000007','BUYER'),
(8,'buyer05','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','孙七','13800000008','BUYER'),
(9,'buyer06','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','周八','13800000009','BUYER'),
(10,'buyer07','$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi','吴九','13800000010','BUYER');

-- 店铺（2 个）
INSERT INTO shops (id, user_id, name, description) VALUES
(1,2,'数码优选','专注手机数码产品，正品保障'),
(2,3,'潮流服饰','时尚服饰，品质生活');

-- 地址
INSERT INTO addresses (user_id, receiver, phone, province, city, district, detail, is_default) VALUES
(4,'张三','13800000004','广东省','深圳市','南山区','科技园路 1 号',1),
(5,'李四','13800000005','北京市','北京市','海淀区','中关村大街 10 号',1);

-- 商品（20 个，覆盖多个分类）
INSERT INTO products (id, shop_id, category_id, title, subtitle, price, original_price, stock, sales, main_image) VALUES
(1,1,1,'iPhone 15 Pro Max 256G 原色钛金属','A17 Pro 芯片 | 4800 万像素 | USB-C',9999.00,10999.00,100,520,'https://picsum.photos/seed/iphone15/400/400'),
(2,1,1,'Xiaomi 15 Ultra 16+512G 白色','骁龙 8 至尊版 | 徕卡光学 | 6000mAh',6499.00,6999.00,200,380,'https://picsum.photos/seed/xiaomi15/400/400'),
(3,1,1,'华为 Mate 70 Pro 512G','麒麟 9100 | 鸿蒙 NEXT | 卫星通信',6999.00,7499.00,150,410,'https://picsum.photos/seed/mate70/400/400'),
(4,1,2,'MacBook Pro 14 M4 Pro 24+512G','M4 Pro 芯片 | Liquid Retina XDR',14999.00,15999.00,50,180,'https://picsum.photos/seed/macbook14/400/400'),
(5,1,2,'ThinkPad X1 Carbon 2025','酷睿 Ultra 7 | 32G+1T | 2.8K OLED',9999.00,11999.00,80,210,'https://picsum.photos/seed/thinkpad/400/400'),
(6,1,2,'iPad Air M3 11 寸 256G','M3 芯片 | Liquid Retina | Pencil Pro',5499.00,5999.00,120,290,'https://picsum.photos/seed/ipadair/400/400'),
(7,1,3,'戴森 V15 Detect 吸尘器','激光探测 | 230AW 吸力 | LCD 屏',4999.00,5499.00,60,150,'https://picsum.photos/seed/dyson/400/400'),
(8,1,3,'小米空调 1.5 匹 新一级能效','变频冷暖 | 自清洁 | 智能互联',1899.00,2299.00,300,520,'https://picsum.photos/seed/xiaomiac/400/400'),
(9,1,3,'索尼 WH-1000XM5 头戴耳机','降噪 | 30h 续航 | LDAC',1999.00,2499.00,200,430,'https://picsum.photos/seed/sonyxm5/400/400'),
(10,1,3,'美的洗烘一体机 10KG','热泵烘干 | 除菌 | 智能投放',3999.00,4599.00,100,180,'https://picsum.photos/seed/midea/400/400'),
(11,2,4,'优衣库摇粒绒外套 秋冬新款','轻量保暖 | 多色可选',199.00,299.00,500,1200,'https://picsum.photos/seed/uniqlo/400/400'),
(12,2,4,'Nike Air Force 1 经典小白鞋','头层牛皮 | 气垫缓震 | 百搭',799.00,899.00,300,680,'https://picsum.photos/seed/af1/400/400'),
(13,2,4,'Levi''s 501 经典直筒牛仔裤','纯棉 | 经典版型 | 多尺码',499.00,599.00,250,420,'https://picsum.photos/seed/levis/400/400'),
(14,2,4,'Columbia 冲锋衣 三合一','防水透气 | 抓绒内胆 | 户外',899.00,1199.00,150,230,'https://picsum.photos/seed/columbia/400/400'),
(15,2,5,'三只松鼠坚果大礼包 1.5kg','每日坚果 | 8 袋装 | 送礼',89.00,129.00,1000,2800,'https://picsum.photos/seed/nuts/400/400'),
(16,2,5,'茅台飞天 53度 500ml','酱香型 | 正品保证 | 带发票',1499.00,1499.00,20,860,'https://picsum.photos/seed/maotai/400/400'),
(17,2,6,'SK-II 神仙水 230ml','Pitera 精华 | 焕肤 | 保湿',1199.00,1599.00,180,520,'https://picsum.photos/seed/skii/400/400'),
(18,2,7,'Kindle Paperwhite 5 电子书','6.8 寸 | 300ppi | 防水',999.00,1099.00,150,310,'https://picsum.photos/seed/kindle/400/400'),
(19,2,8,'Yonex 天斧 100ZZ 羽毛球拍','全碳素 | 专业级 | 含穿线',899.00,1099.00,120,260,'https://picsum.photos/seed/yonex/400/400'),
(20,2,9,'源氏木语 实木书架 5 层','橡木 | 免安装 | 环保',599.00,799.00,80,140,'https://picsum.photos/seed/bookshelf/400/400');

-- 购物车（2 条测试数据）
INSERT INTO cart_items (user_id, product_id, quantity, checked) VALUES
(4,1,1,1),
(4,2,2,1);

-- 订单（3 条不同状态）
INSERT INTO orders (order_no, user_id, total_amount, status, address_snapshot) VALUES
('MM20261229001',4,9999.00,'PENDING_PAYMENT','张三 138****0004 广东省深圳市南山区科技园路 1 号'),
('MM20261229002',5,13497.00,'PENDING_SHIPMENT','李四 138****0005 北京市北京市海淀区中关村大街 10 号'),
('MM20261229003',6,3297.00,'COMPLETED','王五 138****0006 上海市上海市浦东新区世纪大道 100 号');

INSERT INTO order_items (order_id, product_id, product_title, product_image, product_price, quantity) VALUES
(1,1,'iPhone 15 Pro Max 256G 原色钛金属','https://picsum.photos/seed/iphone15/400/400',9999.00,1),
(2,1,'iPhone 15 Pro Max 256G 原色钛金属','https://picsum.photos/seed/iphone15/400/400',9999.00,1),
(2,2,'Xiaomi 15 Ultra 16+512G 白色','https://picsum.photos/seed/xiaomi15/400/400',3499.00,1),
(3,12,'Nike Air Force 1 经典小白鞋','https://picsum.photos/seed/af1/400/400',799.00,2),
(3,15,'三只松鼠坚果大礼包 1.5kg','https://picsum.photos/seed/nuts/400/400',89.00,1),
(3,11,'优衣库摇粒绒外套 秋冬新款','https://picsum.photos/seed/uniqlo/400/400',199.00,11);

-- 评价（2 条）
INSERT INTO reviews (order_id, product_id, user_id, rating, content) VALUES
(3,12,6,5,'鞋子很舒服，做工精细，尺码标准，好评！'),
(3,15,6,4,'坚果新鲜好吃，包装也不错，就是量稍微少了点。');
