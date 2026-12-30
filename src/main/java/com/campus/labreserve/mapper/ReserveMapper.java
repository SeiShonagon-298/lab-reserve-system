package com.campus.labreserve.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.labreserve.entity.Reserve;
import com.campus.labreserve.entity.vo.OccupiedVO;
import com.campus.labreserve.entity.vo.ReserveVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ReserveMapper extends BaseMapper<Reserve> {

    /**
     * 冲突查询：左闭右开区间重叠；状态为已通过，或待审核且结束时间晚于当前时间。
     * 命中联合索引 idx_lab_time (lab_id, start_time, end_time)。
     */
    List<Reserve> findConflicts(@Param("labId") Long labId,
                                @Param("startTime") LocalDateTime startTime,
                                @Param("endTime") LocalDateTime endTime,
                                @Param("now") LocalDateTime now);

    /** 查询某实验室与目标日窗口重叠的已占用时段，口径与冲突查询完全一致。 */
    List<OccupiedVO> findOccupied(@Param("labId") Long labId,
                                  @Param("windowStart") LocalDateTime windowStart,
                                  @Param("windowEnd") LocalDateTime windowEnd,
                                  @Param("now") LocalDateTime now);

    /** 统计删除/停用检查所需的有效预约数量。 */
    long countActiveApproved(@Param("labId") Long labId, @Param("now") LocalDateTime now);
    long countActivePending(@Param("labId") Long labId, @Param("now") LocalDateTime now);

    /** 惰性刷新：已通过且结束时间已过的记录置为已完成。 */
    @Update("UPDATE reserve SET audit_status = 4 WHERE audit_status = 1 AND end_time <= #{now}")
    int refreshCompleted(@Param("now") LocalDateTime now);

    /**
     * 预约展示列表：LEFT JOIN 实验室（不过滤 deleted，以保留历史名称），可按角色/条件筛选。
     * 注意：endDate 为开区间上界（调用方已传入查询截止日的次日），SQL 按 start_time &lt; endDate 过滤。
     */
    List<ReserveVO> selectViews(@Param("userId") Long userId,
                                @Param("labId") Long labId,
                                @Param("auditStatus") Integer auditStatus,
                                @Param("startDate") LocalDate startDate,
                                @Param("endDate") LocalDate endDate,
                                @Param("onlyCounted") boolean onlyCounted);

    /** 统计明细：只计入已通过(1)与已完成(4)，按开始时间所属日期归类，不过滤已删除实验室。 */
    List<ReserveVO> selectStatRows(@Param("startDate") LocalDate startDate,
                                   @Param("endDate") LocalDate endDate,
                                   @Param("labId") Long labId);
}
