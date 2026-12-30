package com.campus.labreserve.service;

import com.campus.labreserve.entity.vo.ReserveVO;
import com.campus.labreserve.entity.vo.StatVO;
import com.campus.labreserve.mapper.ReserveMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 查询统计：只计入已通过(1)与已完成(4)，按开始时间所属日期归类，不过滤已删除实验室（1.7 / 2.8 节）。 */
@Service
public class StatService {
    private final ReserveMapper reserveMapper;
    private final ReserveService reserveService;

    public StatService(ReserveMapper reserveMapper, ReserveService reserveService) {
        this.reserveMapper = reserveMapper;
        this.reserveService = reserveService;
    }

    public StatVO stat(LocalDate startDate, LocalDate endDate, Long labId) {
        reserveService.refreshCompleted();
        // endDate 为包含当日的闭区间，Mapper 使用 < endDateExclusive，故在 Java 层加一天
        LocalDate endDateExclusive = endDate == null ? null : endDate.plusDays(1);
        List<ReserveVO> rows = reserveMapper.selectStatRows(startDate, endDateExclusive, labId);
        reserveService.decorate(rows, LocalDateTime.now());

        StatVO vo = new StatVO();
        vo.setRecords(rows);
        Map<String, long[]> byDay = new LinkedHashMap<>();
        Map<String, long[]> byLab = new LinkedHashMap<>();

        for (ReserveVO r : rows) {
            int status = r.getAuditStatus();
            if (status == 1) {
                vo.setApprovedCount(vo.getApprovedCount() + 1);
            } else if (status == 4) {
                vo.setCompletedCount(vo.getCompletedCount() + 1);
            }
            String day = r.getStartTime().toLocalDate().toString();
            long[] dayArr = byDay.computeIfAbsent(day, k -> new long[2]);
            dayArr[status == 4 ? 1 : 0]++;

            String labName = r.getLabName() == null ? ("实验室#" + r.getLabId()) : r.getLabName();
            long[] labArr = byLab.computeIfAbsent(labName, k -> new long[2]);
            labArr[status == 4 ? 1 : 0]++;
        }
        vo.setTotalCount(vo.getApprovedCount() + vo.getCompletedCount());

        for (Map.Entry<String, long[]> e : byDay.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("day", e.getKey());
            item.put("approved", e.getValue()[0]);
            item.put("completed", e.getValue()[1]);
            item.put("total", e.getValue()[0] + e.getValue()[1]);
            vo.getByDay().add(item);
        }
        for (Map.Entry<String, long[]> e : byLab.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("labName", e.getKey());
            item.put("approved", e.getValue()[0]);
            item.put("completed", e.getValue()[1]);
            item.put("total", e.getValue()[0] + e.getValue()[1]);
            vo.getByLab().add(item);
        }
        return vo;
    }
}
