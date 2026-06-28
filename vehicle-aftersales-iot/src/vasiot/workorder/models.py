"""售后工单（Work Order）模型与状态机。

诊断命中后派生工单，经历：派单 -> 进店 -> 维修 -> 完工 -> 回访。
"""
from __future__ import annotations

from dataclasses import dataclass, field
from datetime import datetime
from enum import Enum


class WoStatus(str, Enum):
    CREATED = "CREATED"        # 已派生
    DISPATCHED = "DISPATCHED"  # 已派服务站
    CHECKED_IN = "CHECKED_IN"  # 已进店
    REPAIRING = "REPAIRING"    # 维修中
    DONE = "DONE"              # 完工
    CLOSED = "CLOSED"          # 已回访关闭


class PayType(str, Enum):
    WARRANTY = "WARRANTY"  # 质保内，免费
    SELF_PAY = "SELF_PAY"  # 自费


@dataclass
class WorkOrder:
    wo_no: str
    vin: str
    # 触发工单的诊断结论
    fault_summary: str
    severity: str
    pay_type: PayType
    status: WoStatus = WoStatus.CREATED
    dealer_code: str | None = None     # 受理服务站
    created_at: datetime | None = None
    parts: list[str] = field(default_factory=list)  # 更换配件
