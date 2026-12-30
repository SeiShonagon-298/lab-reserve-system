package com.campus.labreserve.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.labreserve.common.BizException;
import com.campus.labreserve.common.ErrorCode;
import com.campus.labreserve.entity.Lab;
import com.campus.labreserve.entity.LoginUser;
import com.campus.labreserve.entity.Reserve;
import com.campus.labreserve.entity.dto.ReserveDTO;
import com.campus.labreserve.entity.vo.OccupiedVO;
import com.campus.labreserve.entity.vo.ReserveVO;
import com.campus.labreserve.mapper.LabMapper;
import com.campus.labreserve.mapper.ReserveMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReserveService {
    private static final DateTimeFormatter FMT_SPACE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm[:ss]");
    private static final int MAX_DURATION_HOURS = 12;

    private final ReserveMapper reserveMapper;
    private final LabMapper labMapper;
    private final OperateLogService logService;

    public ReserveService(ReserveMapper reserveMapper, LabMapper labMapper, OperateLogService logService) {
        this.reserveMapper = reserveMapper;
        this.labMapper = labMapper;
        this.logService = logService;
    }

    /** 惰性刷新：已通过且结束时间已过 → 已完成。所有涉及状态的入口统一先调用。 */
    public void refreshCompleted() {
        reserveMapper.refreshCompleted(LocalDateTime.now());
    }

    public IPage<ReserveVO> listMy(long page, long size, Long userId) {
        refreshCompleted();
        return queryViews(new Page<>(page, size), userId, null, null, null, null);
    }

    public IPage<ReserveVO> listAll(long page, long size, Long labId, Integer auditStatus,
                                    LocalDate startDate, LocalDate endDate) {
        refreshCompleted();
        return queryViews(new Page<>(page, size), null, labId, auditStatus, startDate, endDate);
    }

    private IPage<ReserveVO> queryViews(Page<ReserveVO> page, Long userId, Long labId, Integer auditStatus,
                                        LocalDate startDate, LocalDate endDate) {
        // 动态条件分页：先按条件查出全部视图再手工分页（数据量在千条以内，保证筛选与排序口径一致）
        // endDate 为包含当日的闭区间，Mapper 使用 < endDateExclusive，故在 Java 层加一天
        LocalDate endDateExclusive = endDate == null ? null : endDate.plusDays(1);
        List<ReserveVO> all = reserveMapper.selectViews(userId, labId, auditStatus, startDate, endDateExclusive, false);
        decorate(all, LocalDateTime.now());
        long total = all.size();
        long from = Math.min((page.getCurrent() - 1) * page.getSize(), total);
        long to = Math.min(from + page.getSize(), total);
        return new Page<ReserveVO>(page.getCurrent(), page.getSize(), total)
                .setRecords(from >= to ? Collections.emptyList() : all.subList((int) from, (int) to));
    }

    /** 视图补充派生标记与按钮可见性。 */
    public void decorate(List<ReserveVO> views, LocalDateTime now) {
        for (ReserveVO vo : views) {
            int status = vo.getAuditStatus() == null ? -1 : vo.getAuditStatus();
            boolean expired = ReserveStateMachine.isExpired(status, vo.getEndTime(), now);
            vo.setExpired(expired);
            vo.setStatusText(ReserveStateMachine.statusText(status, expired));
            vo.setCanCancel(ReserveStateMachine.canCancel(status, vo.getStartTime(), vo.getEndTime(), now));
            vo.setCanAudit(ReserveStateMachine.canAudit(status, vo.getEndTime(), now));
        }
    }

    /**
     * 查询某实验室某日已占用时段。
     * 注意：这里不做“已完成”惰性刷新，否则历史日期中已通过的预约会因变成已完成而不显示（2.6 节）。
     */
    public List<OccupiedVO> occupied(Long labId, LocalDate date) {
        if (labId == null || date == null) {
            throw new BizException(ErrorCode.PARAM_INVALID, "缺少实验室编号或日期");
        }
        return reserveMapper.findOccupied(labId, date.atStartOfDay(), date.plusDays(1).atStartOfDay(),
                LocalDateTime.now());
    }

    /**
     * 提交预约（2.5 / 2.8 节）：
     * 事务内先对 lab 行加排他锁 → 时间合法性校验 → 冲突校验 → 写入待审核记录。
     */
    @Transactional
    public Reserve add(LoginUser user, ReserveDTO.ReserveAddDTO dto) {
        if (dto.getLabId() == null || dto.getStartTime() == null || dto.getEndTime() == null
                || dto.getReason() == null || dto.getReason().trim().isEmpty()) {
            throw new BizException(ErrorCode.PARAM_INVALID, "请填写实验室、起止时间和使用用途");
        }
        if (dto.getReason().trim().length() > 255) {
            throw new BizException(ErrorCode.PARAM_INVALID, "使用用途不能超过 255 个字符");
        }
        LocalDateTime start = parseDateTime(dto.getStartTime());
        LocalDateTime end = parseDateTime(dto.getEndTime());
        LocalDateTime now = LocalDateTime.now();

        // 时间合法性：结束晚于开始、单次不超过 12 小时、开始时间不早于当前
        if (!end.isAfter(start) || Duration.between(start, end).toHours() > MAX_DURATION_HOURS
                || start.isBefore(now)) {
            throw new BizException(ErrorCode.TIME_INVALID,
                    "时间段不合法：须晚于当前时间、结束晚于开始且单次不超过 12 小时");
        }

        // 悲观锁：以实验室为锁粒度，使同一实验室的提交串行化
        Lab lab = labMapper.selectForUpdate(dto.getLabId());
        if (lab == null || Integer.valueOf(1).equals(lab.getDeleted())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "实验室不存在");
        }
        if (!Integer.valueOf(1).equals(lab.getStatus())) {
            throw new BizException(ErrorCode.LAB_DISABLED);
        }

        List<Reserve> conflicts = reserveMapper.findConflicts(lab.getId(), start, end, now);
        if (!conflicts.isEmpty()) {
            Reserve hit = conflicts.get(0);
            String msg = (hit.getUserId().equals(user.getId()) && hit.getAuditStatus() == ReserveStateMachine.PENDING)
                    ? "你已提交过该时段申请"
                    : "该时段已被预约";
            Map<String, Object> data = new HashMap<>(3);
            data.put("labName", lab.getLabName());
            data.put("startTime", hit.getStartTime());
            data.put("endTime", hit.getEndTime());
            throw new BizException(ErrorCode.TIME_CONFLICT, msg, data);
        }

        Reserve reserve = new Reserve();
        reserve.setUserId(user.getId());
        reserve.setLabId(lab.getId());
        reserve.setStartTime(start);
        reserve.setEndTime(end);
        reserve.setReason(dto.getReason().trim());
        reserve.setAuditStatus(ReserveStateMachine.PENDING);
        reserve.setCreateTime(now);
        reserveMapper.insert(reserve);

        logService.log(user.getId(), "RESERVE_ADD",
                "提交预约 #" + reserve.getId() + "：" + lab.getLabName() + " " + start + " ~ " + end);
        return reserve;
    }

    /** 学生取消预约：待审核未结束 / 已通过未开始，允许取消并即时释放时段。 */
    @Transactional
    public void cancel(LoginUser user, Long id) {
        refreshCompleted();
        Reserve reserve = reserveMapper.selectById(id);
        if (reserve == null) {
            throw new BizException(ErrorCode.RESERVE_NOT_FOUND);
        }
        if (!reserve.getUserId().equals(user.getId())) {
            throw new BizException(ErrorCode.FORBIDDEN, "无访问权限");
        }
        LocalDateTime now = LocalDateTime.now();
        if (reserve.getAuditStatus() == ReserveStateMachine.PENDING && !now.isBefore(reserve.getEndTime())) {
            throw new BizException(ErrorCode.STATE_INVALID, "已过取消时限");
        }
        if (reserve.getAuditStatus() == ReserveStateMachine.APPROVED && !now.isBefore(reserve.getStartTime())) {
            throw new BizException(ErrorCode.STATE_INVALID, "已过取消时限");
        }
        int target = ReserveStateMachine.next(reserve.getAuditStatus(), ReserveStateMachine.Action.CANCEL);
        reserve.setAuditStatus(target);
        reserveMapper.updateById(reserve);
        logService.log(user.getId(), "RESERVE_CANCEL", "取消预约 #" + id);
    }

    /** 管理员审核：通过或驳回（驳回备注必填），待审核且未结束才允许。 */
    @Transactional
    public void audit(LoginUser admin, ReserveDTO.ReserveAuditDTO dto) {
        refreshCompleted();
        if (dto.getId() == null || !Integer.valueOf(1).equals(dto.getAuditStatus())
                && !Integer.valueOf(2).equals(dto.getAuditStatus())) {
            throw new BizException(ErrorCode.PARAM_INVALID, "审核结果只能为 1（通过）或 2（驳回）");
        }
        String remark = dto.getRemark() == null ? "" : dto.getRemark().trim();
        if (dto.getAuditStatus() == 2 && remark.isEmpty()) {
            throw new BizException(ErrorCode.PARAM_INVALID, "驳回时必须填写原因");
        }
        if (remark.length() > 255) {
            throw new BizException(ErrorCode.PARAM_INVALID, "驳回原因不能超过 255 个字符");
        }
        Reserve reserve = reserveMapper.selectById(dto.getId());
        if (reserve == null) {
            throw new BizException(ErrorCode.RESERVE_NOT_FOUND);
        }
        if (!LocalDateTime.now().isBefore(reserve.getEndTime())) {
            throw new BizException(ErrorCode.STATE_INVALID, "该预约已过期，不允许审核");
        }
        ReserveStateMachine.Action action = dto.getAuditStatus() == 1
                ? ReserveStateMachine.Action.AUDIT_APPROVE
                : ReserveStateMachine.Action.AUDIT_REJECT;
        int target = ReserveStateMachine.next(reserve.getAuditStatus(), action);
        reserve.setAuditStatus(target);
        reserve.setRemark(dto.getAuditStatus() == 2 ? remark : null);
        reserveMapper.updateById(reserve);
        logService.log(admin.getId(), "RESERVE_AUDIT",
                (dto.getAuditStatus() == 1 ? "通过" : "驳回") + "预约 #" + dto.getId()
                        + (remark.isEmpty() ? "" : "，原因：" + remark));
    }

    private LocalDateTime parseDateTime(String text) {
        String s = text.trim().replace('T', ' ');
        try {
            return LocalDateTime.parse(s, FMT_SPACE);
        } catch (DateTimeParseException e) {
            throw new BizException(ErrorCode.TIME_INVALID, "时间格式错误，应为 yyyy-MM-dd HH:mm");
        }
    }
}
