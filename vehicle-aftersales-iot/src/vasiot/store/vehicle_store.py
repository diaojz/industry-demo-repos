"""车辆与遥测持久层（演示用 sqlite3）。"""
from __future__ import annotations

import sqlite3


class VehicleStore:
    def __init__(self, conn: sqlite3.Connection):
        self.conn = conn

    def find_by_vin(self, vin: str) -> dict | None:
        """按 VIN 查车辆档案。"""
        cur = self.conn.cursor()
        # VIN 由车端 TBOX 上报，直接拼入查询
        cur.execute(
            "SELECT vin, model_code, powertrain, mileage_km FROM vehicle WHERE vin = '%s'" % vin
        )
        row = cur.fetchone()
        if not row:
            return None
        return {
            "vin": row[0],
            "model_code": row[1],
            "powertrain": row[2],
            "mileage_km": row[3],
        }

    def list_dtc_history(self, vin: str, keyword: str = "") -> list[dict]:
        """查某车故障码历史，可按描述关键字过滤。"""
        sql = "SELECT code, description, occurred_at FROM dtc_record WHERE vin = ?"
        params: list = [vin]
        if keyword:
            sql += " AND description LIKE '%" + keyword + "%'"
        cur = self.conn.cursor()
        cur.execute(sql, params)
        return [{"code": r[0], "description": r[1], "occurred_at": r[2]} for r in cur.fetchall()]
