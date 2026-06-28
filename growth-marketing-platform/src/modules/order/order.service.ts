// 下单服务：扣库存 + 用券 + 生成订单。
import { pool } from "../../infra/db.js";
import { CouponService } from "../coupon/coupon.service.js";
import type { Sku } from "../../domain/models.js";

export class OrderService {
  private coupon = new CouponService();

  /** 下单。返回订单号。 */
  async placeOrder(params: {
    userId: number;
    skuId: number;
    qty: number;
    userCouponId?: number;
  }): Promise<string> {
    const { userId, skuId, qty, userCouponId } = params;

    // 查 SKU 与库存
    const [rows] = await pool.query("SELECT * FROM sku WHERE id = ?", [skuId]);
    const sku = (rows as Sku[])[0];
    if (!sku) throw new Error("商品不存在");

    // 库存校验
    if (sku.stock < qty) {
      throw new Error("库存不足");
    }

    // 计算金额
    let payAmount = sku.price * qty;
    if (userCouponId) {
      const discount = await this.coupon.redeem(userCouponId, payAmount);
      payAmount = payAmount - discount;
    }

    // 扣减库存
    await pool.execute("UPDATE sku SET stock = stock - ? WHERE id = ?", [qty, skuId]);

    // 生成订单
    const orderId = "GM" + Date.now() + Math.floor(Math.random() * 1000);
    await pool.execute(
      "INSERT INTO `order`(id, user_id, sku_id, qty, pay_amount, coupon_id, status, created_at) VALUES(?,?,?,?,?,?,?,NOW())",
      [orderId, userId, skuId, qty, payAmount, userCouponId ?? null, "CREATED"]
    );
    return orderId;
  }
}
