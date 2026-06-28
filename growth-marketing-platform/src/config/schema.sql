-- 增长营销中台 建表脚本

CREATE TABLE `user` (
  id          BIGINT      NOT NULL AUTO_INCREMENT,
  phone       VARCHAR(20) NOT NULL COMMENT '手机号',
  nickname    VARCHAR(64),
  channel     VARCHAR(32) COMMENT '注册渠道 organic/paid/referral',
  utm_source  VARCHAR(64),
  utm_campaign VARCHAR(64),
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sku (
  id     BIGINT NOT NULL AUTO_INCREMENT,
  title  VARCHAR(128),
  price  DECIMAL(10,2) COMMENT '售价(元)',
  stock  INT COMMENT '库存(件)',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `order` (
  id         VARCHAR(40) NOT NULL,
  user_id    BIGINT,
  sku_id     BIGINT,
  qty        INT,
  pay_amount DECIMAL(10,2),
  coupon_id  BIGINT,
  status     VARCHAR(16) DEFAULT 'CREATED',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE coupon_template (
  id            BIGINT NOT NULL AUTO_INCREMENT,
  name          VARCHAR(64),
  threshold     DECIMAL(10,2) COMMENT '满减门槛',
  discount      DECIMAL(10,2) COMMENT '减免金额',
  total_quota   INT COMMENT '总发放量',
  per_user_limit INT COMMENT '每人限领',
  valid_from    DATETIME,
  valid_to      DATETIME,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE user_coupon (
  id          BIGINT NOT NULL AUTO_INCREMENT,
  template_id BIGINT,
  user_id     BIGINT,
  status      VARCHAR(16) DEFAULT 'UNUSED' COMMENT 'UNUSED/USED/EXPIRED',
  received_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_tpl_user (template_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 埋点事件（漏斗/归因/实验的数据源）
CREATE TABLE track_event (
  id         BIGINT NOT NULL AUTO_INCREMENT,
  user_id    BIGINT,
  event_name VARCHAR(64) COMMENT 'view/click/add_cart/order/pay',
  props      JSON,
  idfa       VARCHAR(64) COMMENT 'iOS广告标识',
  oaid       VARCHAR(64) COMMENT 'Android广告标识',
  ip         VARCHAR(45),
  ts         BIGINT,
  dt         DATE,
  PRIMARY KEY (id),
  KEY idx_event_dt (event_name, dt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 归因后的订单（带渠道/活动）
CREATE TABLE attributed_order (
  order_id     VARCHAR(40) NOT NULL,
  utm_campaign VARCHAR(64),
  channel      VARCHAR(32),
  pay_amount   DECIMAL(10,2),
  PRIMARY KEY (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 渠道花费
CREATE TABLE channel_spend (
  id           BIGINT NOT NULL AUTO_INCREMENT,
  utm_campaign VARCHAR(64),
  channel      VARCHAR(32),
  cost         DECIMAL(12,2),
  dt           DATE,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户 RFM 分层结果
CREATE TABLE user_rfm (
  user_id BIGINT NOT NULL,
  r TINYINT, f TINYINT, m TINYINT,
  segment VARCHAR(32),
  PRIMARY KEY (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
