"""车辆与车主领域模型。

售后诊断以 VIN（车架号，Vehicle Identification Number，17 位）为车辆唯一标识，
车端 TBOX（车载通信终端）按 VIN 上报遥测与故障码。
"""
from __future__ import annotations

from dataclasses import dataclass, field
from datetime import datetime
from enum import Enum


class PowertrainType(str, Enum):
    """动力类型。"""
    ICE = "ICE"   # 燃油车
    BEV = "BEV"   # 纯电
    PHEV = "PHEV"  # 插电混动


@dataclass
class Vehicle:
    """车辆档案。"""
    vin: str                 # 车架号，17 位
    model_code: str          # 车型代码
    powertrain: PowertrainType
    sold_at: datetime        # 销售（交付）日期，质保起算点
    # 三电质保里程（公里），仅新能源车有；超出则三电不在质保内
    battery_warranty_km: int = 0
    mileage_km: float = 0.0  # 当前累计里程


@dataclass
class Owner:
    """车主。"""
    owner_id: str
    name: str
    phone: str
    vin_list: list[str] = field(default_factory=list)  # 名下车辆
