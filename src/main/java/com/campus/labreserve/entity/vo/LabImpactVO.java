package com.campus.labreserve.entity.vo;

/** 停用/删除实验室前的受影响预约统计。 */
public class LabImpactVO {
    private Long labId;
    /** 未结束的已通过预约（停用后仍保留，现场协调） */
    private long activeApprovedCount;
    /** 未过期的待审核预约（停用后不再允许审核） */
    private long activePendingCount;
    /** 是否禁止删除 */
    private boolean deleteForbidden;

    public Long getLabId() { return labId; }
    public void setLabId(Long labId) { this.labId = labId; }
    public long getActiveApprovedCount() { return activeApprovedCount; }
    public void setActiveApprovedCount(long activeApprovedCount) { this.activeApprovedCount = activeApprovedCount; }
    public long getActivePendingCount() { return activePendingCount; }
    public void setActivePendingCount(long activePendingCount) { this.activePendingCount = activePendingCount; }
    public boolean isDeleteForbidden() { return deleteForbidden; }
    public void setDeleteForbidden(boolean deleteForbidden) { this.deleteForbidden = deleteForbidden; }
}
