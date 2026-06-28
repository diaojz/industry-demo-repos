package com.eduhub.academic.service;

import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * 排课/选课时间冲突检测。
 *
 * <p>上课时间用 slot 字符串表示，多个时段以逗号分隔，单个时段格式为
 * "星期-起始节-结束节"，如 "MON-1-2"（周一第 1-2 节）、"WED-3-4"。
 * 两个开课只要存在任一星期同一节次重叠，即判定冲突，学生不可同时选。</p>
 */
@Component
public class ScheduleConflictChecker {

    /** 判断两组时间槽是否存在冲突。 */
    public boolean isConflict(String slotsA, String slotsB) {
        Set<String> occupied = expand(slotsA);
        for (String unit : slotsB.split(",")) {
            for (String key : expandUnit(unit.trim())) {
                if (occupied.contains(key)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 把时间槽展开成 "星期-节次" 的占用集合。 */
    private Set<String> expand(String slots) {
        Set<String> set = new HashSet<>();
        for (String unit : slots.split(",")) {
            set.addAll(expandUnit(unit.trim()));
        }
        return set;
    }

    /** 把单个时段 "MON-1-2" 展开为 {MON-1, MON-2}。 */
    private Set<String> expandUnit(String unit) {
        Set<String> set = new HashSet<>();
        String[] parts = unit.split("-");
        if (parts.length != 3) {
            return set;
        }
        String day = parts[0];
        int start = Integer.parseInt(parts[1]);
        int end = Integer.parseInt(parts[2]);
        for (int i = start; i <= end; i++) {
            set.add(day + "-" + i);
        }
        return set;
    }
}
