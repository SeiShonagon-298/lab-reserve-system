package com.campus.labreserve.entity.vo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** 统计视图：只计入已通过(1)与已完成(4)，按开始时间所属日期归类。 */
public class StatVO {
    private long totalCount;
    private long approvedCount;
    private long completedCount;
    private List<Map<String, Object>> byDay = new ArrayList<>();
    private List<Map<String, Object>> byLab = new ArrayList<>();
    private List<ReserveVO> records = new ArrayList<>();

    public long getTotalCount() { return totalCount; }
    public void setTotalCount(long totalCount) { this.totalCount = totalCount; }
    public long getApprovedCount() { return approvedCount; }
    public void setApprovedCount(long approvedCount) { this.approvedCount = approvedCount; }
    public long getCompletedCount() { return completedCount; }
    public void setCompletedCount(long completedCount) { this.completedCount = completedCount; }
    public List<Map<String, Object>> getByDay() { return byDay; }
    public void setByDay(List<Map<String, Object>> byDay) { this.byDay = byDay; }
    public List<Map<String, Object>> getByLab() { return byLab; }
    public void setByLab(List<Map<String, Object>> byLab) { this.byLab = byLab; }
    public List<ReserveVO> getRecords() { return records; }
    public void setRecords(List<ReserveVO> records) { this.records = records; }
}
