"""车端遥测数据模型。

TBOX 通过 4G/5G 周期性回传整车信号：车速、里程、SOC（动力电池荷电状态）、
电池温度、绝缘电阻等，以及通过 OBD-II 读取的 DTC（诊断故障码）。
"""
from __future__ import annotations

from dataclasses import dataclass, field
from datetime import datetime


@dataclass
class TelemetryFrame:
    """一帧遥测快照（按 VIN + 时间）。"""
    vin: str
    ts: datetime
    speed_kmh: float          # 车速
    mileage_km: float         # 累计里程
    soc_pct: float            # 动力电池荷电状态 0~100
    batt_temp_c: float        # 电池最高温度
    insulation_kohm: float    # 绝缘电阻（kΩ），三电安全关键信号
    # 本帧 OBD 读到的活跃故障码（DTC，如 P0A80）
    active_dtc: list[str] = field(default_factory=list)


@dataclass
class DtcRecord:
    """故障码（DTC）记录。

    DTC 编码遵循 SAE J2012：首字母 P=动力 C=底盘 B=车身 U=网络。
    """
    vin: str
    code: str          # 如 P0A80 动力电池性能衰减
    description: str
    occurred_at: datetime
    cleared_at: datetime | None = None  # None 表示仍活跃
