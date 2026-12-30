package com.campus.labreserve.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.labreserve.entity.OperateLog;
import com.campus.labreserve.mapper.OperateLogMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class OperateLogService {
    private final OperateLogMapper logMapper;

    public OperateLogService(OperateLogMapper logMapper) {
        this.logMapper = logMapper;
    }

    /** 记录关键操作日志（RESERVE_ADD / LAB_ADD / RESERVE_AUDIT 等）。 */
    public void log(Long userId, String operateType, String content) {
        if (userId == null) {
            return;
        }
        OperateLog log = new OperateLog();
        log.setUserId(userId);
        log.setOperateType(operateType);
        log.setContent(content == null ? null : content.substring(0, Math.min(255, content.length())));
        log.setCreateTime(LocalDateTime.now());
        logMapper.insert(log);
    }

    public IPage<OperateLog> list(long page, long size, Long userId, String operateType) {
        Page<OperateLog> p = new Page<>(page, size);
        return logMapper.selectPage(p, new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OperateLog>()
                .eq(userId != null, OperateLog::getUserId, userId)
                .eq(operateType != null && !operateType.trim().isEmpty(), OperateLog::getOperateType, operateType)
                .orderByDesc(OperateLog::getCreateTime)
                .orderByDesc(OperateLog::getId));
    }
}
