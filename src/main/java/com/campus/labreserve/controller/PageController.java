package com.campus.labreserve.controller;

import com.campus.labreserve.entity.LoginUser;
import com.campus.labreserve.mapper.LabMapper;
import com.campus.labreserve.util.SessionUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Thymeleaf 页面路由；管理端页面路径使用 /admin/ 前缀，同样受拦截器保护。 */
@Controller
public class PageController {
    private final LabMapper labMapper;

    public PageController(LabMapper labMapper) {
        this.labMapper = labMapper;
    }

    @GetMapping("/")
    public String index() {
        LoginUser user = SessionUtil.get();
        if (user == null) {
            return "redirect:/login";
        }
        return user.isAdmin() ? "redirect:/admin/reserve" : "redirect:/labs";
    }

    @GetMapping("/login")
    public String login(Model model,
                        @RequestParam(required = false) Integer error,
                        @RequestParam(required = false) String msg) {
        if (error != null) {
            model.addAttribute("errorMsg", msg != null && !msg.trim().isEmpty()
                    ? msg
                    : (error == 1003 ? "无访问权限，请使用管理员账号登录"
                    : error == 2002 ? "账号已被禁用"
                    : "未登录或会话失效，请先登录"));
        }
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/labs")
    public String labs() {
        return "labs";
    }

    @GetMapping("/reserve/form")
    public String reserveForm(@RequestParam(required = false) Long labId, Model model) {
        model.addAttribute("labId", labId);
        if (labId != null) {
            model.addAttribute("lab", labMapper.selectById(labId));
        }
        return "reserve-form";
    }

    @GetMapping("/reserve/my/page")
    public String reserveMy() {
        return "reserve-my";
    }

    @GetMapping("/user/profile")
    public String profile() {
        return "profile";
    }

    @GetMapping("/admin/labs")
    public String adminLabs() {
        return "admin/labs";
    }

    @GetMapping("/admin/reserve")
    public String adminReserve() {
        return "admin/reserve";
    }

    @GetMapping("/admin/stat/page")
    public String adminStat() {
        return "admin/stat";
    }

    @GetMapping("/admin/users")
    public String adminUsers() {
        return "admin/users";
    }

    @GetMapping("/admin/logs")
    public String adminLogs() {
        return "admin/logs";
    }
}
