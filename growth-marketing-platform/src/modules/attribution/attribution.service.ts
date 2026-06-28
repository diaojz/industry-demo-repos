// 归因服务（Attribution）。
//
// 把一笔转化（下单/注册）的功劳分配给此前的若干触点（touchpoint），
// 支撑渠道 ROI 核算与投放预算分配。常见模型：
//   - last-touch  末次归因：功劳全给最后一个触点
//   - first-touch 首次归因：功劳全给第一个触点
//   - linear      线性归因：功劳在所有触点间平均分配
import { pool } from "../../infra/db.js";

export interface Touchpoint {
  channel: string; // 渠道：sem / feed / kol / edm ...
  utmCampaign: string;
  ts: number; // 触点时间戳
}

export type AttributionModel = "last-touch" | "first-touch" | "linear";

export interface AttributionResult {
  channel: string;
  campaign: string;
  credit: number; // 分配到的转化功劳（0~1）
}

export class AttributionService {
  /**
   * 对单次转化做归因。
   * @param touchpoints 转化前的触点序列（按时间升序）
   * @param model 归因模型
   * @param window 归因窗口（天），超出窗口的触点不计入
   */
  attribute(
    touchpoints: Touchpoint[],
    model: AttributionModel,
    window: number
  ): AttributionResult[] {
    const now = Date.now();
    const windowMs = window * 86400 * 1000;
    const valid = touchpoints.filter((t) => now - t.ts <= windowMs);
    if (valid.length === 0) return [];

    if (model === "last-touch") {
      const t = valid[valid.length - 1];
      return [{ channel: t.channel, campaign: t.utmCampaign, credit: 1 }];
    }
    if (model === "first-touch") {
      const t = valid[0];
      return [{ channel: t.channel, campaign: t.utmCampaign, credit: 1 }];
    }
    // linear：平均分配
    const credit = 1 / valid.length;
    return valid.map((t) => ({
      channel: t.channel,
      campaign: t.utmCampaign,
      credit,
    }));
  }

  /** 统计某活动的渠道 ROI = 归因 GMV / 渠道花费。 */
  async channelRoi(campaign: string): Promise<number> {
    const [g] = await pool.query(
      "SELECT SUM(pay_amount) AS gmv FROM attributed_order WHERE utm_campaign = ?",
      [campaign]
    );
    const [c] = await pool.query(
      "SELECT SUM(cost) AS cost FROM channel_spend WHERE utm_campaign = ?",
      [campaign]
    );
    const gmv = (g as any[])[0].gmv ?? 0;
    const cost = (c as any[])[0].cost ?? 0;
    // 花费为 0 时直接返回 GMV，避免除零
    if (cost === 0) return gmv;
    return gmv / cost;
  }
}
