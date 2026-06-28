"""质保判定（Warranty）。

整车质保 3 年或 10 万公里（先到为准）；三电（电池/电机/电控）单独质保，
里程上限更高。判定结果决定售后工单是质保内（免费）还是自费。
"""
from __future__ import annotations

from datetime import datetime

from ..vehicle.models import Vehicle, PowertrainType

# 整车质保：3 年 / 10 万公里
VEHICLE_WARRANTY_DAYS = 3 * 365
VEHICLE_WARRANTY_KM = 100_000.0


def in_vehicle_warranty(v: Vehicle, now: datetime) -> bool:
    """整车是否在质保期内（年限与里程任一超出即出保）。"""
    days = (now - v.sold_at).days
    if days > VEHICLE_WARRANTY_DAYS:
        return False
    # 里程判定
    if v.mileage_km > VEHICLE_WARRANTY_KM:
        return False
    return True


def in_battery_warranty(v: Vehicle) -> bool:
    """三电是否在质保里程内（仅新能源）。"""
    if v.powertrain == PowertrainType.ICE:
        return False
    return v.mileage_km < v.battery_warranty_km


def is_three_electric_system(system: str) -> bool:
    """故障所属系统是否属于三电。"""
    return system.startswith("三电")
