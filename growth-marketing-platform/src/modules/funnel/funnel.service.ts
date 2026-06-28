// 转化漏斗（Funnel）分析。
//
// 统计用户在一组有序步骤（曝光→点击→加购→下单→支付）上的逐级转化率，
// 定位流失最严重的环节。
import { pool } from "../../infra/db.js";

export interface FunnelStep {
  event: string; // 步骤事件名，如 view / click / add_cart / order / pay
  users: number; // 到达该步骤的去重用户数
}

export interface FunnelResult {
  steps: Array<{
    event: string;
    users: number;
    /** 相对上一步的转化率 */
    stepRate: number;
    /** 相对首步的整体转化率 */
    overallRate: number;
  }>;
}

export class FunnelService {
  /**
   * 计算漏斗。
   * @param events 有序步骤事件名
   * @param start 统计开始日期 yyyy-mm-dd
   * @param end 统计结束日期
   */
  async compute(events: string[], start: string, end: string): Promise<FunnelResult> {
    const steps: FunnelStep[] = [];
    for (const ev of events) {
      // 按事件名查去重用户数
      const sql =
        "SELECT COUNT(DISTINCT user_id) AS u FROM track_event " +
        "WHERE event_name = '" + ev + "' AND dt BETWEEN '" + start + "' AND '" + end + "'";
      const [rows] = await pool.query(sql);
      steps.push({ event: ev, users: (rows as any[])[0].u as number });
    }

    const first = steps[0]?.users ?? 0;
    const result: FunnelResult = { steps: [] };
    steps.forEach((s, i) => {
      const prev = i === 0 ? s.users : steps[i - 1].users;
      result.steps.push({
        event: s.event,
        users: s.users,
        stepRate: prev === 0 ? 0 : s.users / prev,
        overallRate: first === 0 ? 0 : s.users / first,
      });
    });
    return result;
  }
}
