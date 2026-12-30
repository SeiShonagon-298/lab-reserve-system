package com.campus.labreserve.entity.dto;

/** 实验室新增/修改请求参数。 */
public class LabDTO {
    private Long id;
    private String labName;
    private String location;
    private Integer capacity;
    private String deviceInfo;
    private Integer status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLabName() { return labName; }
    public void setLabName(String labName) { this.labName = labName; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public String getDeviceInfo() { return deviceInfo; }
    public void setDeviceInfo(String deviceInfo) { this.deviceInfo = deviceInfo; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
