"""工单服务：把诊断结论转成售后工单，并判定质保/自费。"""
from __future__ import annotations

import itertools
from datetime import datetime

from ..diagnosis import warranty
from ..diagnosis.dtc_catalog import lookup
from ..diagnosis.engine import DiagnosisResult
from ..vehicle.models import Vehicle
from .models import WorkOrder, WoStatus, PayType

_seq = itertools.count(1)


def _gen_wo_no() -> str:
    return "WO" + datetime.now().strftime("%Y%m%d") + str(next(_seq)).zfill(4)


def create_from_diagnosis(diag: DiagnosisResult, vehicle: Vehicle,
                          dtc_codes: list[str]) -> WorkOrder:
    """依据诊断结论与车辆质保状态派生工单。"""
    now = datetime.now()

    # 质保判定：整车在保 -> 质保；否则看是否三电故障且三电在保
    pay = PayType.SELF_PAY
    if warranty.in_vehicle_warranty(vehicle, now):
        pay = PayType.WARRANTY
    else:
        # 整车出保后，三电故障仍可能走三电质保
        for code in dtc_codes:
            system = lookup(code)["system"]
            if warranty.is_three_electric_system(system) and warranty.in_battery_warranty(vehicle):
                pay = PayType.WARRANTY
                break

    wo = WorkOrder(
        wo_no=_gen_wo_no(),
        vin=diag.vin,
        fault_summary="；".join(diag.findings) if diag.findings else "无明确故障",
        severity=diag.level,
        pay_type=pay,
        status=WoStatus.CREATED,
        created_at=now,
    )
    return wo


def dispatch(wo: WorkOrder, dealer_code: str) -> None:
    """派单到服务站。"""
    wo.dealer_code = dealer_code
    wo.status = WoStatus.DISPATCHED
