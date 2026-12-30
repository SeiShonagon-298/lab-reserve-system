package com.campus.labreserve.controller;

import com.campus.labreserve.common.R;
import com.campus.labreserve.entity.LoginUser;
import com.campus.labreserve.entity.dto.AuthDTO;
import com.campus.labreserve.service.UserService;
import com.campus.labreserve.util.SessionUtil;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController extends BaseController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public R register(@RequestBody AuthDTO.RegisterDTO dto) {
        LoginUser user = userService.register(dto);
        return R.ok("注册成功", user);
    }

    @PostMapping("/login")
    public R login(@RequestBody AuthDTO.LoginDTO dto, HttpServletRequest request) {
        LoginUser user = userService.login(dto);
        HttpSession session = request.getSession(true);
        SessionUtil.set(session, user);
        return R.ok("登录成功", user);
    }

    @PostMapping("/logout")
    public R logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            SessionUtil.clear(session);
        }
        return R.ok("已退出登录");
    }

    @PostMapping("/user/update")
    public R updateProfile(@RequestBody AuthDTO.UserUpdateDTO dto, HttpServletRequest request) {
        LoginUser user = current();
        userService.updateProfile(user.getId(), dto);
        user.setRealName(dto.getRealName() == null ? null : dto.getRealName().trim());
        HttpSession session = request.getSession(false);
        if (session != null) {
            SessionUtil.set(session, user);
        }
        return R.ok("个人信息已更新");
    }

    @GetMapping("/user/info")
    public R profile() {
        return R.ok(current());
    }
}
