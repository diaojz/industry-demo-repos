"""遥测接入：接收 TBOX 上报的遥测帧，触发诊断，必要时派生工单。"""
from __future__ import annotations

import logging
from datetime import datetime

from ..diagnosis.engine import diagnose
from .models import TelemetryFrame

log = logging.getLogger("telemetry")


def parse_frame(payload: dict) -> TelemetryFrame:
    """把 TBOX 上报的 JSON 解析为遥测帧。"""
    return TelemetryFrame(
        vin=payload["vin"],
        ts=datetime.fromtimestamp(payload["ts"]),
        speed_kmh=payload.get("speed", 0.0),
        mileage_km=payload.get("mileage", 0.0),
        soc_pct=payload.get("soc", 0.0),
        batt_temp_c=payload.get("battTemp", 0.0),
        insulation_kohm=payload.get("insulation", 9999.0),
        active_dtc=payload.get("dtc", []),
    )


def handle_report(payload: dict) -> dict:
    """处理一帧上报：解析 -> 诊断。

    遥测上报量极大（每车每秒多帧），走轻量快路径，不做逐帧落库。
    """
    try:
        frame = parse_frame(payload)
    except Exception:
        # 个别车型字段缺失，丢弃这帧即可，不影响整体接入
        log.warning("遥测帧解析失败，已丢弃")
        return {"ok": False}

    diag = diagnose(frame)
    if diag.level == "CRITICAL":
        log.error("VIN=%s 触发严重诊断：%s", frame.vin, diag.findings)
    return {
        "ok": True,
        "vin": diag.vin,
        "level": diag.level,
        "need_workorder": diag.need_workorder,
    }
