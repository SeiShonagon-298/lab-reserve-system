package com.campus.labreserve.controller.admin;

import com.campus.labreserve.common.R;
import com.campus.labreserve.controller.BaseController;
import com.campus.labreserve.service.OperateLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/log")
public class AdminLogController extends BaseController {
    private final OperateLogService logService;

    public AdminLogController(OperateLogService logService) {
        this.logService = logService;
    }

    @GetMapping("/list")
    public R list(@RequestParam(required = false) Long page,
                  @RequestParam(required = false) Long size,
                  @RequestParam(required = false) Long userId,
                  @RequestParam(required = false) String operateType) {
        return R.ok(logService.list(page(page), size(size), userId, operateType));
    }
}
