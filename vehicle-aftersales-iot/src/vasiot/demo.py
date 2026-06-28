"""端到端演示：模拟一辆纯电车上报含绝缘故障的遥测，跑通诊断 -> 质保 -> 工单。

运行：python -m vasiot.demo
"""
from __future__ import annotations

from datetime import datetime, timedelta

from .telemetry.ingest import handle_report
from .telemetry.models import TelemetryFrame
from .diagnosis.engine import diagnose
from .vehicle.models import Vehicle, PowertrainType
from .workorder.service import create_from_diagnosis, dispatch


def main() -> None:
    # 1. 模拟 TBOX 上报一帧（绝缘电阻偏低 + 动力电池绝缘故障码）
    payload = {
        "vin": "LXVAA1234567890AB",
        "ts": datetime.now().timestamp(),
        "speed": 60.0,
        "mileage": 85000.0,
        "soc": 42.0,
        "battTemp": 48.0,
        "insulation": 60.0,         # 低于 100kΩ 阈值
        "dtc": ["P0AA6"],           # 动力电池绝缘电阻过低
    }
    print("== 遥测接入 ==")
    print(handle_report(payload))

    # 2. 取车辆档案（整车已出保：里程 8.5w<10w 但购车已 4 年；三电仍在保）
    vehicle = Vehicle(
        vin=payload["vin"],
        model_code="EV-X1",
        powertrain=PowertrainType.BEV,
        sold_at=datetime.now() - timedelta(days=4 * 365),
        battery_warranty_km=150_000,
        mileage_km=85_000.0,
    )

    # 3. 重新构造诊断帧用于派工单
    frame = TelemetryFrame(
        vin=payload["vin"], ts=datetime.now(),
        speed_kmh=60, mileage_km=85000, soc_pct=42,
        batt_temp_c=48, insulation_kohm=60, active_dtc=["P0AA6"],
    )
    diag = diagnose(frame)

    # 4. 派生工单并判质保
    wo = create_from_diagnosis(diag, vehicle, ["P0AA6"])
    dispatch(wo, dealer_code="DLR-SH-021")
    print("\n== 售后工单 ==")
    print(f"工单号: {wo.wo_no}")
    print(f"VIN: {wo.vin}")
    print(f"严重度: {wo.severity}")
    print(f"结算方式: {wo.pay_type.value}（三电在保 -> 应为质保）")
    print(f"受理服务站: {wo.dealer_code}")
    print(f"故障摘要: {wo.fault_summary}")


if __name__ == "__main__":
    main()
