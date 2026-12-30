package com.campus.labreserve.controller.admin;

import com.campus.labreserve.common.R;
import com.campus.labreserve.controller.BaseController;
import com.campus.labreserve.entity.dto.ReserveDTO;
import com.campus.labreserve.service.ReserveService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/admin/reserve")
public class AdminReserveController extends BaseController {
    private final ReserveService reserveService;

    public AdminReserveController(ReserveService reserveService) {
        this.reserveService = reserveService;
    }

    @GetMapping("/list")
    public R list(@RequestParam(required = false) Long page,
                  @RequestParam(required = false) Long size,
                  @RequestParam(required = false) Long labId,
                  @RequestParam(required = false) Integer auditStatus,
                  @RequestParam(required = false) String startDate,
                  @RequestParam(required = false) String endDate) {
        return R.ok(reserveService.listAll(page(page), size(size), labId, auditStatus,
                parseDate(startDate), parseDate(endDate)));
    }

    @PostMapping("/audit")
    public R audit(@RequestBody ReserveDTO.ReserveAuditDTO dto) {
        reserveService.audit(current(), dto);
        return R.ok("审核完成");
    }
}
