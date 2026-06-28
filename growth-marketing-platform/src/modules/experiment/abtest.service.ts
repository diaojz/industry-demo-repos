// A/B 实验（A/B Test）分流与指标统计。
//
// 按用户 ID 哈希稳定分桶到对照组（control）与实验组（treatment），
// 保证同一用户始终命中同一变体，便于观测核心指标（转化率/客单价）差异。
import { createHash } from "node:crypto";

export interface Experiment {
  key: string; // 实验唯一键
  variants: string[]; // 变体列表，第一个视为对照组
  /** 实验组流量占比 0~1（剩余给对照组），仅两变体时生效 */
  trafficRatio: number;
}

export class AbTestService {
  /** 给用户分配实验变体（稳定分流）。 */
  assign(exp: Experiment, userId: number): string {
    const h = createHash("md5").update(exp.key + ":" + userId).digest("hex");
    // 取哈希前 8 位转 0~1 的桶位
    const bucket = parseInt(h.slice(0, 8), 16) / 0xffffffff;

    if (exp.variants.length === 2) {
      return bucket < exp.trafficRatio ? exp.variants[1] : exp.variants[0];
    }
    // 多变体：均匀分桶
    const idx = Math.floor(bucket * exp.variants.length);
    return exp.variants[idx];
  }

  /**
   * 计算实验组相对对照组的转化率提升（lift）。
   * @returns 提升百分比，正值表示实验组更优
   */
  lift(controlCvr: number, treatmentCvr: number): number {
    if (controlCvr === 0) return 0;
    return (treatmentCvr - controlCvr) / controlCvr;
  }
}
