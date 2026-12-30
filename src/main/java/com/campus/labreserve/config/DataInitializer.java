package com.campus.labreserve.config;

import com.campus.labreserve.entity.Lab;
import com.campus.labreserve.entity.User;
import com.campus.labreserve.mapper.LabMapper;
import com.campus.labreserve.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 系统初始化脚本：写入管理员账号（学生无法自行注册为管理员）与演示实验室数据。
 */
@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserMapper userMapper;
    private final LabMapper labMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    @Value("${app.admin-username}")
    private String adminUsername;
    @Value("${app.admin-password}")
    private String adminPassword;
    @Value("${app.admin-real-name}")
    private String adminRealName;

    public DataInitializer(UserMapper userMapper, LabMapper labMapper, BCryptPasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.labMapper = labMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userMapper.selectByUsername(adminUsername) == null) {
            User admin = new User();
            admin.setUsername(adminUsername);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRealName(adminRealName);
            admin.setRole(1);
            admin.setStatus(1);
            admin.setCreateTime(LocalDateTime.now());
            userMapper.insert(admin);
            log.info("已初始化管理员账号：{}（密码见 application.yml 的 app.admin-password）", adminUsername);
        }
        if (labMapper.selectCount(null) == 0) {
            LocalDateTime now = LocalDateTime.now();
            List<Lab> labs = Arrays.asList(
                    buildLab("计算机组成原理实验室", "实验楼 A301", 40, "PC 40 台、示波器、逻辑分析仪", now),
                    buildLab("软件工程实验室", "实验楼 A402", 48, "工作站 48 台、Git 服务器、投影设备", now),
                    buildLab("网络工程实验室", "实验楼 B205", 36, "路由器、交换机、防火墙、机柜", now),
                    buildLab("嵌入式系统实验室", "实验楼 B310", 30, "开发板、烧录器、示波器、万用表", now)
            );
            for (Lab lab : labs) {
                labMapper.insert(lab);
            }
            log.info("已初始化 {} 条演示实验室数据", labs.size());
        }
    }

    private Lab buildLab(String name, String location, int capacity, String deviceInfo, LocalDateTime now) {
        Lab lab = new Lab();
        lab.setLabName(name);
        lab.setLocation(location);
        lab.setCapacity(capacity);
        lab.setDeviceInfo(deviceInfo);
        lab.setStatus(1);
        lab.setDeleted(0);
        lab.setCreateTime(now);
        return lab;
    }
}
