"""远程诊断引擎：基于遥测帧与故障码做规则判断，输出诊断结论。

诊断结论用于：是否需要远程提醒车主、是否自动派生售后工单、质保判定。
"""
from __future__ import annotations

from dataclasses import dataclass

from ..telemetry.models import TelemetryFrame
from . import dtc_catalog


@dataclass
class DiagnosisResult:
    vin: str
    level: str            # OK / WARN / CRITICAL
    findings: list[str]
    need_workorder: bool  # 是否需要派生售后工单


# 绝缘电阻安全阈值（kΩ）：低于此值判定漏电风险
INSULATION_MIN_KOHM = 100.0
# 电池温度报警阈值（℃）
BATT_TEMP_MAX_C = 55.0


def diagnose(frame: TelemetryFrame) -> DiagnosisResult:
    """对单帧遥测做诊断。"""
    findings: list[str] = []
    level = "OK"

    # 1. 绝缘电阻：三电安全关键
    if frame.insulation_kohm < INSULATION_MIN_KOHM:
        findings.append(
            f"绝缘电阻 {frame.insulation_kohm}kΩ 低于安全阈值 {INSULATION_MIN_KOHM}kΩ，存在漏电风险"
        )
        level = "CRITICAL"

    # 2. 电池温度
    if frame.batt_temp_c > BATT_TEMP_MAX_C:
        findings.append(f"电池温度 {frame.batt_temp_c}℃ 超过报警阈值 {BATT_TEMP_MAX_C}℃")
        if level != "CRITICAL":
            level = "WARN"

    # 3. 活跃故障码
    for code in frame.active_dtc:
        info = dtc_catalog.lookup(code)
        findings.append(f"{code} {info['desc']}（{info['system']}，{info['severity']}）")
        if info["severity"] == "CRITICAL":
            level = "CRITICAL"
        elif info["severity"] == "MAJOR" and level == "OK":
            level = "WARN"

    need_wo = level in ("CRITICAL", "WARN")
    return DiagnosisResult(vin=frame.vin, level=level, findings=findings, need_workorder=need_wo)
