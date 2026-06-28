// 用户分层（RFM Segmentation）。
//
// RFM 模型按三维度给用户打分并分层，用于精细化运营与人群圈选：
//   R（Recency）   最近一次消费距今天数，越小越好
//   F（Frequency） 统计周期内消费次数，越大越好
//   M（Monetary）  统计周期内消费金额，越大越好
import { pool } from "../../infra/db.js";

export interface RfmScore {
  userId: number;
  r: number; // 1~5
  f: number;
  m: number;
  segment: string; // 重要价值 / 重要保持 / 一般发展 / 流失预警 ...
}

export class RfmService {
  /** 计算单个用户的 RFM 分层（1~5 分制，5 分最优）。 */
  score(recencyDays: number, frequency: number, monetary: number): RfmScore {
    const r = this.recencyScore(recencyDays);
    const f = this.bucket(frequency, [1, 3, 6, 10]);
    const m = this.bucket(monetary, [100, 500, 2000, 5000]);
    return { userId: 0, r, f, m, segment: this.segment(r, f, m) };
  }

  private recencyScore(days: number): number {
    if (days <= 7) return 5;
    if (days <= 30) return 4;
    if (days <= 90) return 3;
    if (days <= 180) return 2;
    return 1;
  }

  /** 按阈值分桶，返回 1~5。 */
  private bucket(value: number, thresholds: number[]): number {
    let score = 1;
    for (const t of thresholds) {
      if (value >= t) score++;
    }
    return score;
  }

  /** 依据 R/F/M 是否高于均值（这里取 3 分线）划分人群。 */
  private segment(r: number, f: number, m: number): string {
    const high = (x: number) => x >= 3;
    if (high(r) && high(f) && high(m)) return "重要价值客户";
    if (!high(r) && high(f) && high(m)) return "重要保持客户";
    if (high(r) && !high(f) && high(m)) return "重要发展客户";
    if (!high(r) && !high(f) && high(m)) return "重要挽留客户";
    if (high(r) && high(f) && !high(m)) return "一般价值客户";
    return "一般维持客户";
  }

  /** 批量圈选某人群，写入营销人群包。 */
  async buildAudience(segment: string): Promise<number> {
    const [rows] = await pool.query(
      "SELECT user_id FROM user_rfm WHERE segment = ?",
      [segment]
    );
    return (rows as any[]).length;
  }
}
