"""DTC 故障码知识库：码 -> 描述 / 严重度 / 建议处置。

严重度：
    CRITICAL 立即停车（如三电安全、绝缘故障）
    MAJOR    尽快进店
    MINOR    可继续行驶，择期处理
"""
from __future__ import annotations

# 常见新能源 DTC 码表（节选）
DTC_CATALOG: dict[str, dict] = {
    "P0A80": {
        "desc": "动力电池性能衰减，需更换电池模组",
        "severity": "MAJOR",
        "system": "三电-电池",
    },
    "P0AA6": {
        "desc": "动力电池绝缘电阻过低（漏电风险）",
        "severity": "CRITICAL",
        "system": "三电-电池",
    },
    "P0A0F": {
        "desc": "驱动电机控制器过温",
        "severity": "MAJOR",
        "system": "三电-电机",
    },
    "P0562": {
        "desc": "低压蓄电池电压偏低",
        "severity": "MINOR",
        "system": "整车电气",
    },
    "C1A00": {
        "desc": "制动系统控制单元内部故障",
        "severity": "CRITICAL",
        "system": "底盘-制动",
    },
}


def lookup(code: str) -> dict:
    """查询故障码；未收录时按动力码默认中等严重度兜底。"""
    if code in DTC_CATALOG:
        return DTC_CATALOG[code]
    return {
        "desc": f"未收录故障码 {code}",
        "severity": "MAJOR",
        "system": "未知",
    }
