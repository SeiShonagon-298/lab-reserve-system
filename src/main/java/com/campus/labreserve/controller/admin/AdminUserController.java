package com.campus.labreserve.controller.admin;

import com.campus.labreserve.common.R;
import com.campus.labreserve.controller.BaseController;
import com.campus.labreserve.entity.dto.ReserveDTO;
import com.campus.labreserve.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/user")
public class AdminUserController extends BaseController {
    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/list")
    public R list(@RequestParam(required = false) Long page,
                  @RequestParam(required = false) Long size,
                  @RequestParam(required = false) Integer role,
                  @RequestParam(required = false) Integer status,
                  @RequestParam(required = false) String keyword) {
        return R.ok(userService.listUsers(page(page), size(size), role, status, keyword));
    }

    @PostMapping("/status/{id}")
    public R status(@PathVariable Long id, @RequestBody ReserveDTO.StatusDTO dto) {
        userService.updateStatus(current().getId(), id, dto.getStatus());
        return R.ok("账号状态已更新");
    }
}
