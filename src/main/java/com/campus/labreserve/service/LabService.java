package com.campus.labreserve.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.labreserve.common.BizException;
import com.campus.labreserve.common.ErrorCode;
import com.campus.labreserve.entity.Lab;
import com.campus.labreserve.entity.dto.LabDTO;
import com.campus.labreserve.entity.vo.LabImpactVO;
import com.campus.labreserve.mapper.LabMapper;
import com.campus.labreserve.mapper.ReserveMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class LabService {
    private final LabMapper labMapper;
    private final ReserveMapper reserveMapper;
    private final OperateLogService logService;
    private final ReserveService reserveService;

    public LabService(LabMapper labMapper, ReserveMapper reserveMapper,
                      OperateLogService logService, ReserveService reserveService) {
        this.labMapper = labMapper;
        this.reserveMapper = reserveMapper;
        this.logService = logService;
        this.reserveService = reserveService;
    }

    /**
     * 实验室分页列表：学生只看未删除记录（含停用，前端置灰）；
     * 管理员默认隐藏已删除记录，可通过 showDeleted=true 核对历史。
     */
    public IPage<Lab> list(long page, long size, String keyword, Integer status, boolean admin, boolean showDeleted) {
        Page<Lab> p = new Page<>(page, size);
        return labMapper.selectPage(p, new LambdaQueryWrapper<Lab>()
                .eq(!admin || !showDeleted, Lab::getDeleted, 0)
                .eq(status != null, Lab::getStatus, status)
                .and(keyword != null && !keyword.trim().isEmpty(), w -> w
                        .like(Lab::getLabName, keyword.trim())
                        .or().like(Lab::getLocation, keyword.trim()))
                .orderByDesc(Lab::getId));
    }

    public Lab getById(Long id) {
        return labMapper.selectById(id);
    }

    @Transactional
    public Lab add(Long operatorId, LabDTO dto) {
        validateFields(dto);
        if (labMapper.countByNameActive(dto.getLabName().trim(), null) > 0) {
            throw new BizException(ErrorCode.PARAM_INVALID, "该名称已存在");
        }
        Lab lab = new Lab();
        lab.setLabName(dto.getLabName().trim());
        lab.setLocation(dto.getLocation().trim());
        lab.setCapacity(dto.getCapacity());
        lab.setDeviceInfo(dto.getDeviceInfo() == null ? null : dto.getDeviceInfo().trim());
        lab.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        lab.setDeleted(0);
        lab.setCreateTime(LocalDateTime.now());
        labMapper.insert(lab);
        logService.log(operatorId, "LAB_ADD", "新增实验室：" + lab.getLabName());
        return lab;
    }

    @Transactional
    public Lab update(Long operatorId, LabDTO dto) {
        if (dto.getId() == null) {
            throw new BizException(ErrorCode.PARAM_INVALID, "缺少实验室编号");
        }
        validateFields(dto);
        Lab existing = labMapper.selectById(dto.getId());
        if (existing == null || Integer.valueOf(1).equals(existing.getDeleted())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "实验室不存在");
        }
        if (labMapper.countByNameActive(dto.getLabName().trim(), dto.getId()) > 0) {
            throw new BizException(ErrorCode.PARAM_INVALID, "该名称已存在");
        }
        existing.setLabName(dto.getLabName().trim());
        existing.setLocation(dto.getLocation().trim());
        existing.setCapacity(dto.getCapacity());
        existing.setDeviceInfo(dto.getDeviceInfo() == null ? null : dto.getDeviceInfo().trim());
        if (dto.getStatus() != null) {
            existing.setStatus(dto.getStatus());
        }
        labMapper.updateById(existing);
        logService.log(operatorId, "LAB_UPDATE", "修改实验室：" + existing.getLabName());
        return existing;
    }

    /** 停用/启用：允许停用有存量已通过预约的实验室，由前端二次确认提示受影响条数。 */
    @Transactional
    public void changeStatus(Long operatorId, Long id, Integer status) {
        if (!Integer.valueOf(0).equals(status) && !Integer.valueOf(1).equals(status)) {
            throw new BizException(ErrorCode.PARAM_INVALID, "状态只能为 0 或 1");
        }
        Lab lab = labMapper.selectById(id);
        if (lab == null || Integer.valueOf(1).equals(lab.getDeleted())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "实验室不存在");
        }
        lab.setStatus(status);
        labMapper.updateById(lab);
        logService.log(operatorId, "LAB_STATUS",
                (status == 1 ? "启用" : "停用") + "实验室：" + lab.getLabName());
    }

    /** 停用/删除前的影响评估。 */
    public LabImpactVO impact(Long labId) {
        Lab lab = labMapper.selectById(labId);
        if (lab == null || Integer.valueOf(1).equals(lab.getDeleted())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "实验室不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        LabImpactVO vo = new LabImpactVO();
        vo.setLabId(labId);
        vo.setActiveApprovedCount(reserveMapper.countActiveApproved(labId, now));
        vo.setActivePendingCount(reserveMapper.countActivePending(labId, now));
        vo.setDeleteForbidden(vo.getActiveApprovedCount() + vo.getActivePendingCount() > 0);
        return vo;
    }

    /**
     * 逻辑删除：先惰性刷新已完成状态，再检查是否存在未过期的待审核或未结束的已通过预约；
     * 存在则拒绝（3007）并提示改为停用；无有效预约才置 deleted=1，历史预约仍可统计追溯。
     */
    @Transactional
    public void delete(Long operatorId, Long id) {
        Lab lab = labMapper.selectById(id);
        if (lab == null || Integer.valueOf(1).equals(lab.getDeleted())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "实验室不存在");
        }
        reserveService.refreshCompleted();
        LabImpactVO impact = impact(id);
        if (impact.isDeleteForbidden()) {
            throw new BizException(ErrorCode.LAB_HAS_ACTIVE_RESERVE,
                    "实验室存在有效预约，禁止删除，请先停用");
        }
        labMapper.logicDelete(id);
        logService.log(operatorId, "LAB_DELETE", "逻辑删除实验室：" + lab.getLabName());
    }

    private void validateFields(LabDTO dto) {
        if (dto.getLabName() == null || dto.getLabName().trim().isEmpty() || dto.getLabName().trim().length() > 64
                || dto.getLocation() == null || dto.getLocation().trim().isEmpty() || dto.getLocation().trim().length() > 64
                || dto.getCapacity() == null || dto.getCapacity() <= 0
                || (dto.getDeviceInfo() != null && dto.getDeviceInfo().length() > 255)) {
            throw new BizException(ErrorCode.PARAM_INVALID, "实验室名称、位置、容量（>0）或设备说明格式不正确");
        }
    }
}
