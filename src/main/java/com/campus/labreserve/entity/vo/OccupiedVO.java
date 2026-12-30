package com.campus.labreserve.entity.vo;

import java.time.LocalDateTime;

/** 某实验室某日已占用时段（与冲突查询口径一致）。 */
public class OccupiedVO {
    private Long reserveId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer auditStatus;

    public OccupiedVO() {
    }

    public OccupiedVO(Long reserveId, LocalDateTime startTime, LocalDateTime endTime, Integer auditStatus) {
        this.reserveId = reserveId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.auditStatus = auditStatus;
    }

    public Long getReserveId() { return reserveId; }
    public void setReserveId(Long reserveId) { this.reserveId = reserveId; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public Integer getAuditStatus() { return auditStatus; }
    public void setAuditStatus(Integer auditStatus) { this.auditStatus = auditStatus; }
}
