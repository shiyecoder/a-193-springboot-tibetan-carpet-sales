-- ============================================
-- 藏毯销售平台数据库初始化脚本
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS carpet_shop DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE carpet_shop;

-- ============================================
-- 1. 用户表
-- ============================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `nickname` VARCHAR(100) DEFAULT '' COMMENT '昵称',
  `avatar` VARCHAR(500) DEFAULT '' COMMENT '头像路径',
  `phone` VARCHAR(30) DEFAULT '' COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT '' COMMENT '邮箱',
  `role` TINYINT DEFAULT 2 COMMENT '角色：0-管理员 1-商家 2-消费者',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================
-- 2. 商品分类表
-- ============================================
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `description` VARCHAR(255) DEFAULT '' COMMENT '分类描述',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- ============================================
-- 3. 商品表
-- ============================================
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `name` VARCHAR(200) NOT NULL COMMENT '商品名称',
  `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
  `material` VARCHAR(100) DEFAULT '' COMMENT '材质',
  `pattern` VARCHAR(100) DEFAULT '' COMMENT '图案风格',
  `origin` VARCHAR(100) DEFAULT '' COMMENT '产地',
  `price` DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '价格',
  `stock` INT DEFAULT 0 COMMENT '库存',
  `description` TEXT COMMENT '商品描述',
  `cover_image` VARCHAR(255) DEFAULT '' COMMENT '封面图片',
  `images` TEXT COMMENT '商品图片(JSON数组)',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-下架 1-上架',
  `merchant_id` BIGINT DEFAULT NULL COMMENT '商家ID',
  `sales` INT DEFAULT 0 COMMENT '销量',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_merchant` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- ============================================
-- 4. 购物车表
-- ============================================
DROP TABLE IF EXISTS `cart`;
CREATE TABLE `cart` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '购物车ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `quantity` INT DEFAULT 1 COMMENT '数量',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- ============================================
-- 5. 收货地址表
-- ============================================
DROP TABLE IF EXISTS `address`;
CREATE TABLE `address` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '地址ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `name` VARCHAR(50) DEFAULT '' COMMENT '收货人',
  `phone` VARCHAR(20) DEFAULT '' COMMENT '联系电话',
  `province` VARCHAR(50) DEFAULT '' COMMENT '省',
  `city` VARCHAR(50) DEFAULT '' COMMENT '市',
  `district` VARCHAR(50) DEFAULT '' COMMENT '区',
  `detail` VARCHAR(255) DEFAULT '' COMMENT '详细地址',
  `is_default` TINYINT DEFAULT 0 COMMENT '是否默认：0-否 1-是',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- ============================================
-- 6. 订单表
-- ============================================
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(50) NOT NULL COMMENT '订单编号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `merchant_id` BIGINT DEFAULT NULL COMMENT '商家ID（同商家拆单后冗余）',
  `total_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '订单总额',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0-待付款 1-已付款 2-已发货 3-已完成 4-已取消',
  `address_info` TEXT COMMENT '收货地址快照(JSON)',
  `remark` VARCHAR(500) DEFAULT '' COMMENT '备注',
  `shipping_company` VARCHAR(50) DEFAULT NULL COMMENT '快递公司',
  `tracking_no` VARCHAR(100) DEFAULT NULL COMMENT '快递单号',
  `ship_time` DATETIME DEFAULT NULL COMMENT '发货时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user` (`user_id`),
  KEY `idx_merchant` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ============================================
-- 7. 订单项表
-- ============================================
DROP TABLE IF EXISTS `order_item`;
CREATE TABLE `order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单项ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `product_name` VARCHAR(200) DEFAULT '' COMMENT '商品名称',
  `product_image` VARCHAR(255) DEFAULT '' COMMENT '商品图片',
  `price` DECIMAL(10,2) DEFAULT 0 COMMENT '商品单价',
  `quantity` INT DEFAULT 1 COMMENT '数量',
  PRIMARY KEY (`id`),
  KEY `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单项表';

-- ============================================
-- 8. 评价表
-- ============================================
DROP TABLE IF EXISTS `review`;
CREATE TABLE `review` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `order_id` BIGINT DEFAULT NULL COMMENT '订单ID',
  `rating` TINYINT DEFAULT 5 COMMENT '评分1-5',
  `content` TEXT COMMENT '评价内容',
  `images` TEXT COMMENT '评价图片(JSON数组)',
  `reply` TEXT COMMENT '商家回复',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_product` (`product_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- ============================================
-- 9. 文化知识表
-- ============================================
DROP TABLE IF EXISTS `culture`;
CREATE TABLE `culture` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '文化ID',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT COMMENT '内容',
  `cover_image` VARCHAR(255) DEFAULT '' COMMENT '封面图片',
  `category` VARCHAR(50) DEFAULT '' COMMENT '分类：历史/工艺/纹样/产地',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-隐藏 1-显示',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文化知识表';

-- ============================================
-- 10. 公告表
-- ============================================
DROP TABLE IF EXISTS `announcement`;
CREATE TABLE `announcement` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
  `content` TEXT COMMENT '公告内容',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-隐藏 1-显示',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ============================================
-- 插入测试数据
-- ============================================

-- 用户数据（密码均为123456）
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `avatar`, `phone`, `email`, `role`, `status`) VALUES
('admin', '123456', '系统管理员', '', '13800000001', 'admin@carpet.com', 0, 1),
('merchant1', '123456', '扎西藏毯坊', '', '13800000002', 'merchant1@carpet.com', 1, 1),
('merchant2', '123456', '雪域织坊', '', '13800000003', 'merchant2@carpet.com', 1, 1),
('merchant3', '123456', '格桑花地毯', '', '13800000004', 'merchant3@carpet.com', 1, 1),
('user1', '123456', '旅行者小王', '', '13800000005', 'user1@carpet.com', 2, 1),
('user2', '123456', '收藏爱好者', '', '13800000006', 'user2@carpet.com', 2, 1),
('user3', '123456', '设计师小李', '', '13800000007', 'user3@carpet.com', 2, 1),
('user4', '123456', '文化研究者', '', '13800000008', 'user4@carpet.com', 2, 1),
('user5', '123456', '家居达人', '', '13800000009', 'user5@carpet.com', 2, 1),
('user6', '123456', '藏毯爱好者', '', '13800000010', 'user6@carpet.com', 2, 1),
('user7', '123456', '民族风粉丝', '', '13800000011', 'user7@carpet.com', 2, 1),
('user8', '123456', '装修新手', '', '13800000012', 'user8@carpet.com', 2, 1);

-- 分类数据
INSERT INTO `category` (`name`, `description`, `sort`, `status`) VALUES
('传统手工藏毯', '纯手工编织的传统藏毯，工艺精湛', 1, 1),
('现代艺术藏毯', '融合现代设计元素的藏毯', 2, 1),
('挂毯装饰', '适合墙面装饰的藏毯挂件', 3, 1),
('坐垫靠垫', '藏毯工艺制作的坐垫靠垫', 4, 1),
('地毯', '大尺寸藏毯地毯', 5, 1),
('定制藏毯', '可按需定制的藏毯产品', 6, 1);

-- 商品数据
INSERT INTO `product` (`name`, `category_id`, `material`, `pattern`, `origin`, `price`, `stock`, `description`, `cover_image`, `status`, `merchant_id`, `sales`) VALUES
('经典八宝纹手工藏毯 120x180cm', 1, '纯羊毛', '八宝纹', '青海西宁', 3680.00, 15, '采用青海高原优质羊毛，纯手工编织，八宝纹寓意吉祥如意。毯面细腻柔软，色彩持久不褪。', '', 1, 2, 48),
('雪莲花纹藏毯 90x150cm', 1, '纯羊毛', '雪莲花纹', '西藏日喀则', 2980.00, 20, '以藏区神圣的雪莲花为主题，色彩鲜明，手感温润，适合客厅或书房装饰。', '', 1, 2, 35),
('吉祥云纹现代藏毯 150x200cm', 2, '羊毛混纺', '云纹', '青海海东', 2280.00, 30, '将传统吉祥云纹与现代简约设计相结合，适合现代家居风格。', '', 1, 2, 62),
('藏式几何纹样挂毯 60x90cm', 3, '纯羊毛', '几何纹', '甘肃甘南', 1580.00, 25, '精美的几何纹样挂毯，适合墙面装饰，展现藏族艺术之美。', '', 1, 3, 28),
('卍字纹禅修坐垫 50x50cm', 4, '纯羊毛', '卍字纹', '四川阿坝', 680.00, 50, '传统卍字纹坐垫，柔软舒适，适合禅修冥想使用。', '', 1, 3, 89),
('柿蒂花纹大地毯 200x300cm', 5, '纯羊毛', '柿蒂花纹', '青海西宁', 8960.00, 8, '大尺寸纯手工藏毯，柿蒂花纹华贵典雅，适合大客厅或会议厅。', '', 1, 2, 12),
('现代抽象纹藏毯 120x170cm', 2, '羊毛混纺', '抽象纹', '青海海西', 1980.00, 35, '现代抽象艺术与藏毯工艺的完美结合，年轻时尚。', '', 1, 3, 55),
('龙凤呈祥婚庆藏毯 150x200cm', 1, '纯羊毛', '龙凤纹', '西藏拉萨', 5680.00, 10, '龙凤呈祥寓意婚庆喜事，精品手工编织，收藏送礼佳品。', '', 1, 2, 18),
('格桑花田园风藏毯 100x150cm', 2, '羊毛混纺', '格桑花纹', '青海玉树', 1680.00, 40, '格桑花是藏族人心中的幸福之花，田园风格温馨怡人。', '', 1, 4, 72),
('雪山日照金山挂毯 80x120cm', 3, '纯羊毛', '风景纹', '西藏日喀则', 2680.00, 18, '以珠穆朗玛峰日照金山为灵感创作，意境深远。', '', 1, 3, 31),
('藏蓝色素雅坐垫 45x45cm', 4, '棉麻混纺', '素色纹', '甘肃甘南', 380.00, 80, '藏蓝素色坐垫，简约大方，日常实用。', '', 1, 4, 120),
('五彩经幡纹地毯 180x250cm', 5, '纯羊毛', '经幡纹', '青海果洛', 6880.00, 12, '五彩经幡象征五行元素，大气磅礴，适合别墅装饰。', '', 1, 2, 9),
('唐卡风格精品藏毯 100x150cm', 1, '真丝混纺', '唐卡纹', '西藏拉萨', 12800.00, 5, '融入唐卡绘画元素的顶级藏毯，真丝混纺，极致奢华。', '', 1, 3, 6),
('彩虹条纹现代藏毯 80x120cm', 2, '羊毛混纺', '条纹', '青海海东', 980.00, 60, '彩虹条纹充满活力，适合儿童房或休闲区。', '', 1, 4, 95),
('莲花纹冥想垫 直径60cm', 4, '纯羊毛', '莲花纹', '四川甘孜', 580.00, 45, '圆形莲花纹冥想垫，寓意清净吉祥。', '', 1, 3, 67),
('藏式花边走廊毯 60x200cm', 5, '纯羊毛', '花边纹', '青海西宁', 1880.00, 22, '窄长型走廊藏毯，传统花边装饰，实用美观。', '', 1, 2, 38),
('高原牦牛纹手工藏毯 90x120cm', 1, '牦牛绒', '牦牛纹', '西藏那曲', 4280.00, 8, '采用珍贵牦牛绒编织，牦牛纹代表高原精神。', '', 1, 3, 15),
('星空藏蓝现代地毯 160x230cm', 2, '羊毛混纺', '星空纹', '青海海西', 3280.00, 18, '星空蓝配色现代感十足，藏毯工艺打造的艺术地毯。', '', 1, 4, 42),
('佛眼纹壁挂毯 50x70cm', 3, '纯羊毛', '佛眼纹', '西藏日喀则', 1280.00, 30, '佛眼纹壁挂毯，庄严肃穆，适合禅房装饰。', '', 1, 2, 25),
('民族风拼色靠垫 40x40cm', 4, '棉麻混纺', '拼色纹', '甘肃甘南', 280.00, 100, '多色拼接民族风靠垫，价格亲民，日常家居必备。', '', 1, 4, 156);

-- 收货地址数据
INSERT INTO `address` (`user_id`, `name`, `phone`, `province`, `city`, `district`, `detail`, `is_default`) VALUES
(5, '王小明', '13800000005', '北京市', '朝阳区', '三里屯', '三里屯路88号1单元301', 1),
(5, '王小明', '13800000005', '上海市', '浦东新区', '陆家嘴', '世纪大道100号', 0),
(6, '张收藏', '13800000006', '广东省', '深圳市', '南山区', '科技园南路66号', 1),
(7, '李设计', '13800000007', '浙江省', '杭州市', '西湖区', '文三路500号', 1),
(8, '陈文化', '13800000008', '四川省', '成都市', '武侯区', '人民南路四段68号', 1),
(9, '赵家居', '13800000009', '江苏省', '南京市', '鼓楼区', '中山路88号', 1),
(10, '刘藏毯', '13800000010', '青海省', '西宁市', '城中区', '西大街120号', 1),
(11, '孙民族', '13800000011', '甘肃省', '兰州市', '城关区', '张掖路77号', 1);

-- 订单数据
INSERT INTO `orders` (`order_no`, `user_id`, `total_amount`, `status`, `address_info`, `remark`, `create_time`) VALUES
('ORD20250201001', 5, 3680.00, 3, '{"name":"王小明","phone":"13800000005","address":"北京市朝阳区三里屯路88号"}', '请用木箱包装', '2025-02-01 10:30:00'),
('ORD20250203002', 5, 2980.00, 3, '{"name":"王小明","phone":"13800000005","address":"北京市朝阳区三里屯路88号"}', '', '2025-02-03 14:20:00'),
('ORD20250205003', 6, 1580.00, 3, '{"name":"张收藏","phone":"13800000006","address":"广东省深圳市南山区科技园南路66号"}', '送礼用，包装精美些', '2025-02-05 09:15:00'),
('ORD20250207004', 7, 680.00, 2, '{"name":"李设计","phone":"13800000007","address":"浙江省杭州市西湖区文三路500号"}', '', '2025-02-07 16:45:00'),
('ORD20250210005', 8, 8960.00, 1, '{"name":"陈文化","phone":"13800000008","address":"四川省成都市武侯区人民南路四段68号"}', '大件走物流', '2025-02-10 11:00:00'),
('ORD20250212006', 9, 1980.00, 3, '{"name":"赵家居","phone":"13800000009","address":"江苏省南京市鼓楼区中山路88号"}', '', '2025-02-12 08:30:00'),
('ORD20250214007', 10, 5680.00, 2, '{"name":"刘藏毯","phone":"13800000010","address":"青海省西宁市城中区西大街120号"}', '情人节礼物，小心轻放', '2025-02-14 13:14:00'),
('ORD20250215008', 5, 1680.00, 0, '{"name":"王小明","phone":"13800000005","address":"上海市浦东新区世纪大道100号"}', '', '2025-02-15 17:00:00'),
('ORD20250216009', 11, 2680.00, 1, '{"name":"孙民族","phone":"13800000011","address":"甘肃省兰州市城关区张掖路77号"}', '', '2025-02-16 10:20:00'),
('ORD20250218010', 6, 12800.00, 3, '{"name":"张收藏","phone":"13800000006","address":"广东省深圳市南山区科技园南路66号"}', '高端收藏品，一定要保护好', '2025-02-18 15:30:00'),
('ORD20250219011', 7, 980.00, 3, '{"name":"李设计","phone":"13800000007","address":"浙江省杭州市西湖区文三路500号"}', '', '2025-02-19 09:50:00'),
('ORD20250220012', 8, 380.00, 4, '{"name":"陈文化","phone":"13800000008","address":"四川省成都市武侯区人民南路四段68号"}', '取消订单', '2025-02-20 12:00:00'),
('ORD20250221013', 9, 6880.00, 1, '{"name":"赵家居","phone":"13800000009","address":"江苏省南京市鼓楼区中山路88号"}', '别墅客厅用', '2025-02-21 14:30:00'),
('ORD20250222014', 10, 280.00, 3, '{"name":"刘藏毯","phone":"13800000010","address":"青海省西宁市城中区西大街120号"}', '', '2025-02-22 16:40:00'),
('ORD20250223015', 12, 4280.00, 2, '{"name":"装修新手","phone":"13800000012","address":"湖北省武汉市洪山区光谷大道99号"}', '', '2025-02-23 11:10:00');

-- 订单项数据
INSERT INTO `order_item` (`order_id`, `product_id`, `product_name`, `product_image`, `price`, `quantity`) VALUES
(1, 1, '经典八宝纹手工藏毯 120x180cm', '', 3680.00, 1),
(2, 2, '雪莲花纹藏毯 90x150cm', '', 2980.00, 1),
(3, 4, '藏式几何纹样挂毯 60x90cm', '', 1580.00, 1),
(4, 5, '卍字纹禅修坐垫 50x50cm', '', 680.00, 1),
(5, 6, '柿蒂花纹大地毯 200x300cm', '', 8960.00, 1),
(6, 7, '现代抽象纹藏毯 120x170cm', '', 1980.00, 1),
(7, 8, '龙凤呈祥婚庆藏毯 150x200cm', '', 5680.00, 1),
(8, 9, '格桑花田园风藏毯 100x150cm', '', 1680.00, 1),
(9, 10, '雪山日照金山挂毯 80x120cm', '', 2680.00, 1),
(10, 13, '唐卡风格精品藏毯 100x150cm', '', 12800.00, 1),
(11, 14, '彩虹条纹现代藏毯 80x120cm', '', 980.00, 1),
(12, 11, '藏蓝色素雅坐垫 45x45cm', '', 380.00, 1),
(13, 12, '五彩经幡纹地毯 180x250cm', '', 6880.00, 1),
(14, 20, '民族风拼色靠垫 40x40cm', '', 280.00, 1),
(15, 17, '高原牦牛纹手工藏毯 90x120cm', '', 4280.00, 1);

-- 评价数据
INSERT INTO `review` (`user_id`, `product_id`, `order_id`, `rating`, `content`, `images`, `reply`, `create_time`) VALUES
(5, 1, 1, 5, '品质非常好，羊毛手感特别柔软，八宝纹做工精细，放在客厅很有档次！', '[]', '感谢您的好评，欢迎再次选购！', '2025-02-05 10:00:00'),
(5, 2, 2, 4, '雪莲花图案很漂亮，颜色也很正，就是发货稍微慢了一点。', '[]', '抱歉给您带来不便，我们会改进物流速度。', '2025-02-08 14:30:00'),
(6, 4, 3, 5, '作为挂毯装饰效果非常好，几何纹样精美，已经推荐给朋友了。', '[]', '谢谢推荐，您的朋友下单可以享受老客优惠哦！', '2025-02-10 09:20:00'),
(9, 7, 6, 5, '现代风格的藏毯很适合我家装修风格，质量也不错。', '[]', '', '2025-02-18 11:00:00'),
(6, 13, 10, 5, '唐卡风格的藏毯太美了，真丝混纺的手感无与伦比，收藏价值很高。', '[]', '感谢您对臧毯艺术的热爱与支持！', '2025-02-25 16:00:00'),
(7, 14, 11, 4, '彩虹条纹很好看，放在工作室很有活力，面料偏薄了一些。', '[]', '', '2025-02-24 10:30:00'),
(10, 20, 14, 5, '价格很实惠，民族风格鲜明，买了好几个换着用。', '[]', '多谢光顾，下次多买还有优惠！', '2025-02-26 14:00:00'),
(5, 9, 8, 4, '格桑花图案的藏毯很温馨，材质也可以，推荐入手。', '[]', '', '2025-02-20 08:45:00');

-- 文化知识数据
INSERT INTO `culture` (`title`, `content`, `cover_image`, `category`, `status`, `create_time`) VALUES
('藏毯的千年历史', '藏毯的历史可以追溯到两千多年前，早在吐蕃时期，藏族先民就已经掌握了精湛的毛纺织技艺。藏毯最初是游牧民族为了抵御高原严寒而编织的实用品，后来随着文化的发展，逐渐融入了丰富的宗教和艺术元素，成为藏族文化的重要载体。\n\n在公元七世纪的吐蕃王朝时期，藏毯编织技艺已经相当成熟。松赞干布统一西藏后，与唐朝和尼泊尔的文化交流促进了藏毯工艺的进一步发展。唐卡绘画中的佛像、莲花、祥云等元素开始大量出现在藏毯图案中。\n\n到了明清时期，藏毯不仅是日常用品，更成为了贡品和贸易商品。特别是青海西宁地区，因地处丝绸之路南线，成为了藏毯生产和贸易的重要中心。\n\n近现代以来，藏毯作为非物质文化遗产受到国家保护，编织技艺得以传承和发展。如今，藏毯已经走向世界，成为中国民族文化对外交流的重要名片。', '', '历史', 1, '2025-01-10 10:00:00'),
('藏毯编织工艺详解', '藏毯的编织工艺是一门精湛的手工技艺，主要包括以下几个核心步骤：\n\n一、选材\n优质的藏毯首先要选用高原羊毛。青海和西藏的高原绵羊因生长在海拔3000米以上的地区，毛质细密、弹性好、保暖性强。牦牛绒则是更为珍贵的材质，柔软度和保暖性更佳。\n\n二、纺线\n将洗净的羊毛用传统纺锤纺成粗细均匀的毛线，然后根据需要进行染色。传统染料多取自天然植物和矿物，如核桃皮、石榴皮、靛蓝等。\n\n三、设计图案\n图案设计是藏毯最具艺术性的环节。设计师根据传统纹样和现代需求，在方格纸上绘制图案，确定每一个结点的颜色。\n\n四、编织\n藏毯采用"8字扣"技法编织，这是藏毯区别于其他地毯的核心工艺。编织者坐在织机前，根据图纸在经线上逐行打结。一名熟练的织工每天大约能编织0.5-1平方米。\n\n五、整理\n编织完成后，需要经过剪花、洗毯、晾晒、修边等多道工序，最终形成成品。', '', '工艺', 1, '2025-01-15 14:00:00'),
('藏毯传统纹样的文化寓意', '藏毯纹样是藏族文化的视觉语言，每一种纹样都蕴含着深厚的文化内涵：\n\n一、八宝纹（八吉祥）\n包括法轮、法螺、宝伞、白盖、莲花、宝瓶、金鱼、吉祥结八种图案，是藏传佛教中最常见的吉祥符号，寓意圆满、福报无量。\n\n二、龙凤纹\n龙凤纹在藏毯中常用于婚庆和重要场合，象征和谐、尊贵与祥瑞。\n\n三、莲花纹\n莲花在藏传佛教中象征纯洁与智慧，"出淤泥而不染"的特性使其成为修行的象征。\n\n四、卍字纹\n卍字纹是藏族文化中的吉祥符号，代表永恒与和谐，常用于坐垫和修行用品。\n\n五、云纹\n祥云纹象征吉祥如意，福运绵长，是藏毯中常见的装饰性纹样。\n\n六、雪山纹\n以喜马拉雅山脉为灵感的雪山纹，象征高原精神和藏族人民对自然的敬畏。\n\n七、格桑花纹\n格桑花是藏族人心中的幸福之花，代表美好和希望。', '', '纹样', 1, '2025-01-20 09:00:00'),
('藏毯核心产区分布', '中国藏毯的核心产区主要分布在以下地区：\n\n一、青海西宁\n西宁是中国最大的藏毯生产基地，拥有"中国藏毯之都"的美誉。这里的藏毯以选材精良、工艺精湛著称，产品远销欧美等国际市场。\n\n二、西藏拉萨与日喀则\n西藏是藏毯的发源地，拉萨和日喀则的藏毯保留了最传统的编织工艺和纹样设计。这里的藏毯带有浓郁的宗教文化特色。\n\n三、甘肃甘南\n甘南藏族自治州的藏毯以草原风格著称，纹样粗犷豪放，色彩明快。\n\n四、四川阿坝与甘孜\n四川藏区的藏毯融合了汉藏文化元素，风格较为多元化，坐垫和小型织品是其特色。\n\n五、青海玉树与果洛\n玉树和果洛地区的藏毯以牦牛绒制品闻名，工艺保留了游牧民族的原始特色。\n\n各产区的藏毯各具特色，共同构成了中国藏毯产业的丰富版图。', '', '产地', 1, '2025-01-25 11:00:00'),
('藏毯的保养与收藏指南', '藏毯是一种珍贵的手工艺品，正确的保养方法可以延长其使用寿命：\n\n一、日常保养\n1. 定期用吸尘器清洁，避免灰尘堆积\n2. 避免阳光直射，防止褪色\n3. 保持室内适当湿度，防止羊毛干燥开裂\n\n二、清洗方法\n1. 建议每年专业清洗1-2次\n2. 小面积污渍可用温水和中性洗涤剂轻轻擦拭\n3. 不可使用强碱性清洁剂\n4. 清洗后平铺晾干，不要悬挂\n\n三、存放注意\n1. 长期不用的藏毯应卷起存放，不要折叠\n2. 放入防虫剂，防止虫蛀\n3. 存放环境保持干燥通风\n\n四、收藏价值\n优质的手工藏毯具有较高的收藏价值，年份越久的藏毯往往价值越高。选择收藏时应关注：编织密度、材质、图案完整性和保存状况。', '', '工艺', 1, '2025-02-01 15:00:00'),
('藏毯中的色彩密码', '藏毯的色彩运用蕴含着丰富的文化密码：\n\n红色：在藏族文化中代表神圣和勇敢，常用于宗教题材的藏毯\n蓝色：象征天空和智慧，藏蓝色是最具代表性的藏毯底色\n黄色/金色：代表财富和佛法，常用于高档藏毯的点缀\n白色：象征纯洁和善良，常与莲花纹搭配\n绿色：代表生命和自然，多用于田园风格藏毯\n黑色：象征大地和沉稳，常作为边框装饰色\n\n传统藏毯的染色工艺使用天然植物和矿物染料，色泽沉稳持久，与化学染料的鲜亮色彩形成鲜明对比。这种独特的色彩质感是手工藏毯的重要鉴别特征之一。', '', '工艺', 1, '2025-02-05 10:30:00');

-- 公告数据
INSERT INTO `announcement` (`title`, `content`, `status`, `create_time`) VALUES
('藏毯销售平台正式上线', '亲爱的用户，欢迎来到藏毯销售平台！我们致力于为您提供最优质的藏毯产品和最深入的藏毯文化体验。平台汇集了来自青海、西藏、甘肃、四川等核心产区的精品藏毯，让您足不出户即可选购心仪的藏毯产品。', 1, '2025-01-01 00:00:00'),
('春节特惠活动公告', '春节将至，本平台推出"新春藏毯节"活动：全场藏毯9折优惠，满3000元减300元，精选年货藏毯礼盒限量发售。活动时间：2025年1月20日至2月15日。', 1, '2025-01-18 10:00:00'),
('关于物流配送时效说明', '尊敬的用户，由于手工藏毯属于特殊商品，需要专业包装后发货。一般商品3-5个工作日内发货，定制商品15-30个工作日内发货。物流全程可追踪，如有问题请联系客服。', 1, '2025-01-25 09:00:00'),
('藏毯真伪鉴别知识分享', '近期市场上出现部分仿冒手工藏毯的机织产品，本平台承诺所有商品均为正品手工藏毯，附带产地证书和工艺认证。购买时请注意辨别，如有疑问欢迎咨询。', 1, '2025-02-10 14:00:00'),
('平台升级维护通知', '为了给您提供更好的购物体验，平台将于2025年3月1日凌晨2:00-6:00进行系统升级维护。届时部分功能可能暂时无法使用，敬请谅解。', 1, '2025-02-20 16:00:00');

-- 购物车测试数据
INSERT INTO `cart` (`user_id`, `product_id`, `quantity`) VALUES
(5, 3, 1),
(5, 9, 2),
(6, 17, 1),
(7, 11, 3),
(7, 15, 1),
(8, 14, 2),
(9, 1, 1),
(10, 18, 1);

-- ============================================
-- 11. 消息表（消费者与商家沟通）
-- ============================================
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `from_user_id` BIGINT NOT NULL COMMENT '发送人ID',
  `to_user_id` BIGINT NOT NULL COMMENT '接收人ID',
  `product_id` BIGINT DEFAULT NULL COMMENT '关联商品ID（可选）',
  `content` TEXT NOT NULL COMMENT '消息内容',
  `is_read` TINYINT DEFAULT 0 COMMENT '是否已读：0-未读 1-已读',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_from` (`from_user_id`),
  KEY `idx_to` (`to_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- ============================================
-- 已存在数据库的升级脚本（首次安装可忽略报错）
-- ============================================
-- 给 orders 表补充 merchant_id 字段（兼容旧数据）
-- 若执行 init.sql 全量初始化，下面 ALTER 会失败但不影响（字段已存在）
-- ALTER TABLE orders ADD COLUMN merchant_id BIGINT DEFAULT NULL COMMENT '商家ID' AFTER user_id;
-- ALTER TABLE orders ADD KEY idx_merchant (merchant_id);

-- 回填 orders.merchant_id（按订单第一项的商品 merchant_id 设置）
UPDATE orders o
JOIN (
  SELECT oi.order_id, MIN(p.merchant_id) AS m_id
  FROM order_item oi
  JOIN product p ON oi.product_id = p.id
  GROUP BY oi.order_id
) t ON o.id = t.order_id
SET o.merchant_id = t.m_id
WHERE o.merchant_id IS NULL;

-- ============================================
-- 12. 兼容旧库：补充订单发货字段（重复执行安全）
-- ============================================
-- 旧库升级（取消注释后执行）
-- ALTER TABLE orders ADD COLUMN shipping_company VARCHAR(50) DEFAULT NULL COMMENT '快递公司' AFTER remark;
-- ALTER TABLE orders ADD COLUMN tracking_no VARCHAR(100) DEFAULT NULL COMMENT '快递单号' AFTER shipping_company;
-- ALTER TABLE orders ADD COLUMN ship_time DATETIME DEFAULT NULL COMMENT '发货时间' AFTER tracking_no;
