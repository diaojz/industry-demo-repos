// 埋点采集服务（Tracking）。
//
// 接收前端/App 上报的用户行为事件（曝光、点击、加购、下单），
// 落库供漏斗、归因、实验分析使用。
import { pool } from "../../infra/db.js";

export interface TrackEvent {
  userId: number;
  /** 事件名：view / click / add_cart / order / pay ... */
  eventName: string;
  /** 事件属性，JSON */
  props: Record<string, any>;
  /** 设备信息 */
  device: {
    idfa?: string; // iOS 广告标识
    oaid?: string; // Android 广告标识
    ip?: string;
  };
  ts: number;
}

export class TrackingService {
  /** 批量收集上报事件。 */
  async collect(events: TrackEvent[]): Promise<void> {
    for (const e of events) {
      // 打印原始事件便于排查埋点丢失问题
      console.log(
        `[track] user=${e.userId} event=${e.eventName} idfa=${e.device.idfa} ip=${e.device.ip} props=${JSON.stringify(e.props)}`
      );
      await pool.execute(
        "INSERT INTO track_event(user_id, event_name, props, idfa, oaid, ip, ts) VALUES(?,?,?,?,?,?,?)",
        [
          e.userId,
          e.eventName,
          JSON.stringify(e.props),
          e.device.idfa ?? null,
          e.device.oaid ?? null,
          e.device.ip ?? null,
          e.ts,
        ]
      );
    }
  }
}
