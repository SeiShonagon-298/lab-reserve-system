package com.campus.labreserve.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String realName;
    private String phone;
    /** 0 学生，1 管理员 */
    private Integer role;
    /** 0 禁用，1 启用 */
    private Integer status;
    private LocalDateTime createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    /** 输出视图，绝不携带密码字段。 */
    public UserSafeVO toSafe() {
        return new UserSafeVO(this);
    }

    public static class UserSafeVO {
        private Long id;
        private String username;
        private String realName;
        private String phone;
        private Integer role;
        private Integer status;
        private LocalDateTime createTime;

        public UserSafeVO(User u) {
            this.id = u.id;
            this.username = u.username;
            this.realName = u.realName;
            this.phone = u.phone;
            this.role = u.role;
            this.status = u.status;
            this.createTime = u.createTime;
        }
        public Long getId() { return id; }
        public String getUsername() { return username; }
        public String getRealName() { return realName; }
        public String getPhone() { return phone; }
        public Integer getRole() { return role; }
        public Integer getStatus() { return status; }
        public LocalDateTime getCreateTime() { return createTime; }
    }
}
