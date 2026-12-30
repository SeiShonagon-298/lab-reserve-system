package com.campus.labreserve.entity;

import java.io.Serializable;

/**
 * 会话对象：只含编号、账号、姓名、角色，不含密码及实体其它字段（设计文档 2.8 节）。
 */
public class LoginUser implements Serializable {
    private Long id;
    private String username;
    private String realName;
    private Integer role;

    public LoginUser() {
    }

    public LoginUser(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.realName = user.getRealName();
        this.role = user.getRole();
    }

    public boolean isAdmin() {
        return role != null && role == 1;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }
}
