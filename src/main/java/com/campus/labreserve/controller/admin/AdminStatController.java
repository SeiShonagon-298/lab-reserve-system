package com.campus.labreserve.controller.admin;

import com.campus.labreserve.common.R;
import com.campus.labreserve.controller.BaseController;
import com.campus.labreserve.service.StatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/stat")
public class AdminStatController extends BaseController {
    private final StatService statService;

    public AdminStatController(StatService statService) {
        this.statService = statService;
    }

    @GetMapping
    public R stat(@RequestParam(required = false) String startDate,
                  @RequestParam(required = false) String endDate,
                  @RequestParam(required = false) Long labId) {
        return R.ok(statService.stat(parseDate(startDate), parseDate(endDate), labId));
    }
}
