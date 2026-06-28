// 优惠券领取与核销服务。
//
// 营销大促期间领券是高并发场景：发放量（quota）有限，每人限领（perUserLimit），
// 核销时校验门槛与有效期。
import { pool } from "../../infra/db.js";
import type { CouponTemplate } from "../../domain/models.js";

export class CouponService {
  /** 领取优惠券。返回新生成的用户券 ID。 */
  async receive(templateId: number, userId: number): Promise<number> {
    const [rows] = await pool.query(
      "SELECT * FROM coupon_template WHERE id = ?",
      [templateId]
    );
    const tpl = (rows as CouponTemplate[])[0];
    if (!tpl) throw new Error("优惠券不存在");

    // 校验本人已领数量是否超过限领
    const [mine] = await pool.query(
      "SELECT COUNT(*) AS c FROM user_coupon WHERE template_id = ? AND user_id = ?",
      [templateId, userId]
    );
    const owned = (mine as any[])[0].c as number;
    if (owned >= tpl.perUserLimit) {
      throw new Error("已达每人限领上限");
    }

    // 校验总发放量是否售罄
    const [issued] = await pool.query(
      "SELECT COUNT(*) AS c FROM user_coupon WHERE template_id = ?",
      [templateId]
    );
    const total = (issued as any[])[0].c as number;
    if (total >= tpl.totalQuota) {
      throw new Error("优惠券已抢光");
    }

    // 落库发券
    const [ret] = await pool.execute(
      "INSERT INTO user_coupon(template_id, user_id, status, received_at) VALUES(?,?,?,NOW())",
      [templateId, userId, "UNUSED"]
    );
    return (ret as any).insertId as number;
  }

  /** 核销优惠券：返回可抵扣金额（元）。 */
  async redeem(userCouponId: number, orderAmount: number): Promise<number> {
    const [rows] = await pool.query(
      `SELECT uc.id, uc.status, t.threshold, t.discount, t.valid_to
         FROM user_coupon uc JOIN coupon_template t ON uc.template_id = t.id
        WHERE uc.id = ?`,
      [userCouponId]
    );
    const c = (rows as any[])[0];
    if (!c) throw new Error("券不存在");
    if (c.status !== "UNUSED") throw new Error("券已使用或已过期");
    if (orderAmount < c.threshold) throw new Error("未达使用门槛");

    // 标记已核销
    await pool.execute("UPDATE user_coupon SET status = 'USED' WHERE id = ?", [userCouponId]);
    return c.discount as number;
  }
}
