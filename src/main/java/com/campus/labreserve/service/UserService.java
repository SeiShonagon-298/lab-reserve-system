package com.campus.labreserve.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.labreserve.common.BizException;
import com.campus.labreserve.common.ErrorCode;
import com.campus.labreserve.entity.LoginUser;
import com.campus.labreserve.entity.User;
import com.campus.labreserve.entity.dto.AuthDTO;
import com.campus.labreserve.mapper.UserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final OperateLogService logService;

    public UserService(UserMapper userMapper, BCryptPasswordEncoder passwordEncoder, OperateLogService logService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.logService = logService;
    }

    /** 学生注册：角色固定为 0，用户名唯一，密码 6—20 位且两次一致。 */
    @Transactional
    public LoginUser register(AuthDTO.RegisterDTO dto) {
        String username = dto.getUsername() == null ? "" : dto.getUsername().trim();
        String password = dto.getPassword() == null ? "" : dto.getPassword();
        String realName = dto.getRealName() == null ? "" : dto.getRealName().trim();
        String phone = dto.getPhone() == null ? "" : dto.getPhone().trim();

        if (username.isEmpty() || username.length() > 32 || realName.isEmpty() || realName.length() > 32
                || phone.length() > 20) {
            throw new BizException(ErrorCode.PARAM_INVALID, "账号、姓名或联系电话格式不正确");
        }
        if (password.length() < 6 || password.length() > 20) {
            throw new BizException(ErrorCode.PARAM_INVALID, "密码长度须为 6—20 位");
        }
        if (!password.equals(dto.getConfirmPassword())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "两次输入的密码不一致");
        }
        if (userMapper.selectByUsername(username) != null) {
            throw new BizException(ErrorCode.USERNAME_EXISTS);
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRealName(realName);
        user.setPhone(phone.isEmpty() ? null : phone);
        user.setRole(0);
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);

        logService.log(user.getId(), "REGISTER", "学生注册：" + username);
        return new LoginUser(user);
    }

    /** 登录：账号不存在与密码错误不区分提示，禁用账号返回 2002。 */
    public LoginUser login(AuthDTO.LoginDTO dto) {
        String username = dto.getUsername() == null ? "" : dto.getUsername().trim();
        String password = dto.getPassword() == null ? "" : dto.getPassword();
        if (username.isEmpty() || password.isEmpty()) {
            throw new BizException(ErrorCode.LOGIN_FAILED);
        }
        User user = userMapper.selectByUsername(username);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new BizException(ErrorCode.LOGIN_FAILED);
        }
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw new BizException(ErrorCode.ACCOUNT_DISABLED);
        }
        logService.log(user.getId(), "LOGIN", "登录成功：" + username);
        return new LoginUser(user);
    }

    /** 本人修改个人信息，只能改 realName / phone，不改角色与状态。 */
    public void updateProfile(Long userId, AuthDTO.UserUpdateDTO dto) {
        String realName = dto.getRealName() == null ? "" : dto.getRealName().trim();
        String phone = dto.getPhone() == null ? "" : dto.getPhone().trim();
        if (realName.isEmpty() || realName.length() > 32 || phone.length() > 20) {
            throw new BizException(ErrorCode.PARAM_INVALID, "姓名或联系电话格式不正确");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.NOT_LOGIN);
        }
        user.setRealName(realName);
        user.setPhone(phone.isEmpty() ? null : phone);
        userMapper.updateById(user);
        logService.log(userId, "USER_UPDATE", "修改个人信息：" + user.getUsername());
    }

    public IPage<User.UserSafeVO> listUsers(long page, long size, Integer role, Integer status, String keyword) {
        Page<User> p = new Page<>(page, size);
        IPage<User> rows = userMapper.selectPage(p, new LambdaQueryWrapper<User>()
                .eq(role != null, User::getRole, role)
                .eq(status != null, User::getStatus, status)
                .and(keyword != null && !keyword.trim().isEmpty(), w -> w
                        .like(User::getUsername, keyword.trim())
                        .or().like(User::getRealName, keyword.trim()))
                .orderByDesc(User::getCreateTime)
                .orderByDesc(User::getId));
        List<User.UserSafeVO> vos = rows.getRecords().stream().map(User::toSafe).collect(Collectors.toList());
        return new Page<User.UserSafeVO>(rows.getCurrent(), rows.getSize(), rows.getTotal()).setRecords(vos);
    }

    /** 启用/禁用学生账号；目标为管理员时拒绝并返回 1003。 */
    public void updateStatus(Long operatorId, Long targetId, Integer status) {
        if (!Integer.valueOf(0).equals(status) && !Integer.valueOf(1).equals(status)) {
            throw new BizException(ErrorCode.PARAM_INVALID, "账号状态只能为 0 或 1");
        }
        User target = userMapper.selectById(targetId);
        if (target == null) {
            throw new BizException(ErrorCode.PARAM_INVALID, "用户不存在");
        }
        if (Integer.valueOf(1).equals(target.getRole())) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        target.setStatus(status);
        userMapper.updateById(target);
        logService.log(operatorId, "USER_STATUS",
                (status == 1 ? "启用" : "禁用") + "学生账号：" + target.getUsername());
    }
}
