package com.campus.labreserve.entity.dto;

/** 预约、审核、状态切换相关请求参数。 */
public class ReserveDTO {
    public static class ReserveAddDTO {
        private Long labId;
        /** 支持 yyyy-MM-dd HH:mm[:ss] 与 yyyy-MM-ddTHH:mm[:ss] 两种格式 */
        private String startTime;
        private String endTime;
        /** 使用用途与人数说明（表15 的人数并入用途说明） */
        private String reason;

        public Long getLabId() { return labId; }
        public void setLabId(Long labId) { this.labId = labId; }
        public String getStartTime() { return startTime; }
        public void setStartTime(String startTime) { this.startTime = startTime; }
        public String getEndTime() { return endTime; }
        public void setEndTime(String endTime) { this.endTime = endTime; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }

    public static class ReserveAuditDTO {
        private Long id;
        private Integer auditStatus;
        private String remark;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Integer getAuditStatus() { return auditStatus; }
        public void setAuditStatus(Integer auditStatus) { this.auditStatus = auditStatus; }
        public String getRemark() { return remark; }
        public void setRemark(String remark) { this.remark = remark; }
    }

    public static class StatusDTO {
        private Integer status;

        public Integer getStatus() { return status; }
        public void setStatus(Integer status) { this.status = status; }
    }
}
