package com.campus.labreserve.controller;

import com.campus.labreserve.common.BizException;
import com.campus.labreserve.common.ErrorCode;
import com.campus.labreserve.common.R;
import com.campus.labreserve.entity.Lab;
import com.campus.labreserve.service.LabService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LabController extends BaseController {
    private final LabService labService;

    public LabController(LabService labService) {
        this.labService = labService;
    }

    @GetMapping("/lab/list")
    public R list(@RequestParam(required = false) Long page,
                  @RequestParam(required = false) Long size,
                  @RequestParam(required = false) String keyword,
                  @RequestParam(required = false) Integer status,
                  @RequestParam(required = false, defaultValue = "false") boolean showDeleted) {
        boolean admin = current().isAdmin();
        return R.ok(labService.list(page(page), size(size), keyword, status, admin, admin && showDeleted));
    }

    @GetMapping("/lab/{id}")
    public R detail(@PathVariable Long id) {
        Lab lab = labService.getById(id);
        if (lab == null || Integer.valueOf(1).equals(lab.getDeleted())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "实验室不存在");
        }
        return R.ok(lab);
    }
}
