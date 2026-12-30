package com.campus.labreserve.entity.vo;

import java.time.LocalDateTime;

/** 预约展示视图，包含派生标记（已过期）与操作可见性标记。 */
public class ReserveVO {
    private Long id;
    private Long userId;
    private String username;
    private String realName;
    private Long labId;
    private String labName;
    private String location;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String reason;
    private Integer auditStatus;
    private String statusText;
    private String remark;
    private LocalDateTime createTime;
    /** 派生标记：待审核且当前时间晚于结束时间 */
    private boolean expired;
    /** 取消按钮是否展示（学生端） */
    private boolean canCancel;
    /** 通过/驳回按钮是否展示（管理端） */
    private boolean canAudit;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public Long getLabId() { return labId; }
    public void setLabId(Long labId) { this.labId = labId; }
    public String getLabName() { return labName; }
    public void setLabName(String labName) { this.labName = labName; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Integer getAuditStatus() { return auditStatus; }
    public void setAuditStatus(Integer auditStatus) { this.auditStatus = auditStatus; }
    public String getStatusText() { return statusText; }
    public void setStatusText(String statusText) { this.statusText = statusText; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public boolean isExpired() { return expired; }
    public void setExpired(boolean expired) { this.expired = expired; }
    public boolean isCanCancel() { return canCancel; }
    public void setCanCancel(boolean canCancel) { this.canCancel = canCancel; }
    public boolean isCanAudit() { return canAudit; }
    public void setCanAudit(boolean canAudit) { this.canAudit = canAudit; }
}
