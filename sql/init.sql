-- ============================================
-- MiniMall 数据库初始化脚本
-- 数据库：minimall
-- ============================================

SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS minimall DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE minimall;

-- 1. 用户表
DROP TABLE IF EXISTS users;
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  nickname VARCHAR(50),
  phone VARCHAR(20),
  avatar VARCHAR(255),
  role ENUM('BUYER','SELLER','ADMIN') NOT NULL DEFAULT 'BUYER',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. 收货地址表
DROP TABLE IF EXISTS addresses;
CREATE TABLE addresses (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  receiver VARCHAR(50) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  province VARCHAR(50),
  city VARCHAR(50),
  district VARCHAR(50),
  detail VARCHAR(255) NOT NULL,
  is_default TINYINT(1) DEFAULT 0,
  FOREIGN KEY (user_id) REFERENCES users(id),
  INDEX idx_user (user_id)
) ENGINE=InnoDB;

-- 3. 店铺表
DROP TABLE IF EXISTS shops;
CREATE TABLE shops (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  name VARCHAR(100) NOT NULL,
  description VARCHAR(500),
  logo VARCHAR(255),
  status TINYINT DEFAULT 1 COMMENT '1=正常 0=关闭',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id),
  UNIQUE INDEX uk_name (name),
  INDEX idx_user (user_id)
) ENGINE=InnoDB;

-- 4. 商品分类表
DROP TABLE IF EXISTS categories;
CREATE TABLE categories (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  sort_order INT DEFAULT 0,
  icon VARCHAR(255),
  UNIQUE INDEX uk_name (name)
) ENGINE=InnoDB;

-- 5. 商品表
DROP TABLE IF EXISTS products;
CREATE TABLE products (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  shop_id BIGINT NOT NULL,
  category_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  subtitle VARCHAR(300),
  price DECIMAL(10,2) NOT NULL,
  original_price DECIMAL(10,2),
  stock INT NOT NULL DEFAULT 0,
  sales INT NOT NULL DEFAULT 0,
  main_image VARCHAR(500),
  detail TEXT,
  status TINYINT DEFAULT 1 COMMENT '1=上架 0=下架',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (shop_id) REFERENCES shops(id),
  FOREIGN KEY (category_id) REFERENCES categories(id),
  INDEX idx_shop (shop_id),
  INDEX idx_category (category_id),
  INDEX idx_price (price),
  INDEX idx_status_created (status, created_at)
) ENGINE=InnoDB;

-- 6. 商品图片表
DROP TABLE IF EXISTS product_images;
CREATE TABLE product_images (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  image_url VARCHAR(500) NOT NULL,
  sort_order INT DEFAULT 0,
  FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
  INDEX idx_product (product_id)
) ENGINE=InnoDB;

-- 7. 购物车表
DROP TABLE IF EXISTS cart_items;
CREATE TABLE cart_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  quantity INT NOT NULL DEFAULT 1,
  checked TINYINT(1) DEFAULT 1 COMMENT '1=勾选 0=未勾选',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (product_id) REFERENCES products(id),
  UNIQUE INDEX uk_user_product (user_id, product_id),
  INDEX idx_user (user_id)
) ENGINE=InnoDB;

-- 8. 订单表
DROP TABLE IF EXISTS orders;
CREATE TABLE orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '订单编号',
  user_id BIGINT NOT NULL,
  total_amount DECIMAL(12,2) NOT NULL,
  status ENUM('PENDING_PAYMENT','PENDING_SHIPMENT','PENDING_RECEIPT','COMPLETED','CANCELLED') DEFAULT 'PENDING_PAYMENT',
  address_snapshot VARCHAR(500) NOT NULL COMMENT '下单时地址快照',
  remark VARCHAR(500),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id),
  INDEX idx_user_status (user_id, status),
  INDEX idx_created (created_at)
) ENGINE=InnoDB;

-- 9. 订单项表
DROP TABLE IF EXISTS order_items;
CREATE TABLE order_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  product_title VARCHAR(200) NOT NULL COMMENT '商品标题快照',
  product_image VARCHAR(500) COMMENT '商品图片快照',
  product_price DECIMAL(10,2) NOT NULL COMMENT '成交价格快照',
  quantity INT NOT NULL,
  FOREIGN KEY (order_id) REFERENCES orders(id),
  FOREIGN KEY (product_id) REFERENCES products(id),
  INDEX idx_order (order_id)
) ENGINE=InnoDB;

-- 10. 商品评价表
DROP TABLE IF EXISTS reviews;
CREATE TABLE reviews (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  rating TINYINT NOT NULL COMMENT '1-5 星',
  content VARCHAR(500),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (order_id) REFERENCES orders(id),
  FOREIGN KEY (product_id) REFERENCES products(id),
  FOREIGN KEY (user_id) REFERENCES users(id),
  UNIQUE INDEX uk_order_product (order_id, product_id),
  INDEX idx_product (product_id)
) ENGINE=InnoDB;

SET FOREIGN_KEY_CHECKS = 1;

