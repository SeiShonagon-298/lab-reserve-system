package com.campus.labreserve.controller.admin;

import com.campus.labreserve.common.R;
import com.campus.labreserve.controller.BaseController;
import com.campus.labreserve.entity.dto.LabDTO;
import com.campus.labreserve.entity.dto.ReserveDTO;
import com.campus.labreserve.service.LabService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/lab")
public class AdminLabController extends BaseController {
    private final LabService labService;

    public AdminLabController(LabService labService) {
        this.labService = labService;
    }

    @PostMapping("/add")
    public R add(@RequestBody LabDTO dto) {
        return R.ok("新增成功", labService.add(current().getId(), dto));
    }

    @PostMapping("/update")
    public R update(@RequestBody LabDTO dto) {
        return R.ok("修改成功", labService.update(current().getId(), dto));
    }

    @PostMapping("/delete/{id}")
    public R delete(@PathVariable Long id) {
        labService.delete(current().getId(), id);
        return R.ok("删除成功");
    }

    @PostMapping("/status/{id}")
    public R status(@PathVariable Long id, @RequestBody ReserveDTO.StatusDTO dto) {
        labService.changeStatus(current().getId(), id, dto.getStatus());
        return R.ok("状态已更新");
    }

    /** 停用或删除前的受影响预约条数，供前端二次确认提示。 */
    @GetMapping("/impact/{id}")
    public R impact(@PathVariable Long id) {
        return R.ok(labService.impact(id));
    }
}
