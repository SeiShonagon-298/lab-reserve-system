package com.campus.labreserve.controller;

import com.campus.labreserve.common.R;
import com.campus.labreserve.entity.dto.ReserveDTO;
import com.campus.labreserve.service.ReserveService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
public class ReserveController extends BaseController {
    private final ReserveService reserveService;

    public ReserveController(ReserveService reserveService) {
        this.reserveService = reserveService;
    }

    @GetMapping("/reserve/occupied")
    public R occupied(@RequestParam Long labId, @RequestParam String date) {
        LocalDate d = parseDate(date);
        return R.ok(reserveService.occupied(labId, d));
    }

    @PostMapping("/reserve/add")
    public R add(@RequestBody ReserveDTO.ReserveAddDTO dto) {
        return R.ok("预约申请已提交，等待管理员审核", reserveService.add(current(), dto));
    }

    @GetMapping("/reserve/my")
    public R my(@RequestParam(required = false) Long page,
                @RequestParam(required = false) Long size) {
        return R.ok(reserveService.listMy(page(page), size(size), current().getId()));
    }

    @PostMapping("/reserve/cancel/{id}")
    public R cancel(@PathVariable Long id) {
        reserveService.cancel(current(), id);
        return R.ok("预约已取消，时段已释放");
    }
}
