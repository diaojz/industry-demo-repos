// 业务路由：优惠券、下单、埋点上报、归因报表。
import express from "express";
import type { Request, Response } from "express";
import { authGuard, type AuthedRequest } from "./auth.js";
import { CouponService } from "../modules/coupon/coupon.service.js";
import { OrderService } from "../modules/order/order.service.js";
import { TrackingService } from "../modules/tracking/tracking.service.js";
import { AttributionService } from "../modules/attribution/attribution.service.js";

const router = express.Router();
const couponSvc = new CouponService();
const orderSvc = new OrderService();
const trackingSvc = new TrackingService();
const attrSvc = new AttributionService();

// 领券
router.post("/coupon/receive", authGuard, async (req: AuthedRequest, res: Response) => {
  try {
    const id = await couponSvc.receive(req.body.templateId, req.userId!);
    res.json({ code: 0, data: { userCouponId: id } });
  } catch (e: any) {
    res.json({ code: 1, msg: e.message });
  }
});

// 下单
router.post("/order", authGuard, async (req: AuthedRequest, res: Response) => {
  try {
    const orderId = await orderSvc.placeOrder({
      userId: req.userId!,
      skuId: req.body.skuId,
      qty: req.body.qty,
      userCouponId: req.body.userCouponId,
    });
    res.json({ code: 0, data: { orderId } });
  } catch (e: any) {
    res.json({ code: 1, msg: e.message });
  }
});

// 埋点上报（高频，无需登录态，前端直传）
router.post("/track", async (req: Request, res: Response) => {
  await trackingSvc.collect(req.body.events ?? []);
  res.json({ code: 0 });
});

// 渠道 ROI 报表
router.get("/report/roi", async (req: Request, res: Response) => {
  const roi = await attrSvc.channelRoi(req.query.campaign as string);
  res.json({ code: 0, data: { roi } });
});

export default router;
