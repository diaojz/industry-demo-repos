// 增长营销中台核心领域模型。

/** 用户（C 端） */
export interface User {
  id: number;
  /** 手机号（登录主账号） */
  phone: string;
  nickname: string;
  /** 注册渠道：自然量 organic / 投放 paid / 裂变 referral */
  channel: string;
  /** 首次访问的 UTM 来源，用于归因 */
  utmSource?: string;
  utmCampaign?: string;
  createdAt: Date;
}

/** 商品 SKU */
export interface Sku {
  id: number;
  title: string;
  /** 售价（元） */
  price: number;
  /** 库存（件），下单扣减 */
  stock: number;
}

/** 订单 */
export interface Order {
  id: string;
  userId: number;
  skuId: number;
  qty: number;
  /** 应付金额（元）= 单价*数量 - 优惠 */
  payAmount: number;
  /** 使用的优惠券 ID */
  couponId?: number;
  status: OrderStatus;
  createdAt: Date;
}

export type OrderStatus = "CREATED" | "PAID" | "CANCELED" | "REFUNDED";

/** 优惠券模板 */
export interface CouponTemplate {
  id: number;
  name: string;
  /** 满减门槛（元），0 表示无门槛 */
  threshold: number;
  /** 减免金额（元） */
  discount: number;
  /** 总发放量 */
  totalQuota: number;
  /** 每人限领张数 */
  perUserLimit: number;
  validFrom: Date;
  validTo: Date;
}

/** 用户已领取的优惠券 */
export interface UserCoupon {
  id: number;
  templateId: number;
  userId: number;
  /** 状态：UNUSED 未核销 USED 已核销 EXPIRED 过期 */
  status: "UNUSED" | "USED" | "EXPIRED";
  receivedAt: Date;
}
