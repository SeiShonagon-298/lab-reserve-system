package com.campus.labreserve.service;

import com.campus.labreserve.common.BizException;
import com.campus.labreserve.common.ErrorCode;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 预约状态机：状态只在业务层按允许的转换集合变更（设计文档 2.5 节）。
 * 0 待审核 / 1 已通过 / 2 已驳回 / 3 已取消 / 4 已完成
 */
public final class ReserveStateMachine {
    public static final int PENDING = 0;
    public static final int APPROVED = 1;
    public static final int REJECTED = 2;
    public static final int CANCELLED = 3;
    public static final int COMPLETED = 4;

    public enum Action {
        AUDIT_APPROVE, AUDIT_REJECT, CANCEL, FINISH
    }

    private static final Map<Key, Integer> TRANSITIONS = new HashMap<>();

    static {
        TRANSITIONS.put(new Key(PENDING, Action.AUDIT_APPROVE), APPROVED);
        TRANSITIONS.put(new Key(PENDING, Action.AUDIT_REJECT), REJECTED);
        TRANSITIONS.put(new Key(PENDING, Action.CANCEL), CANCELLED);
        TRANSITIONS.put(new Key(APPROVED, Action.CANCEL), CANCELLED);
        TRANSITIONS.put(new Key(APPROVED, Action.FINISH), COMPLETED);
    }

    private ReserveStateMachine() {
    }

    /** 校验并返回目标状态；不合法则抛出 3004。 */
    public static int next(int current, Action action) {
        Integer target = TRANSITIONS.get(new Key(current, action));
        if (target == null) {
            throw new BizException(ErrorCode.STATE_INVALID);
        }
        return target;
    }

    /** 派生标记：待审核且当前时间晚于结束时间（不作为新状态）。 */
    public static boolean isExpired(int status, LocalDateTime endTime, LocalDateTime now) {
        return status == PENDING && endTime != null && now.isAfter(endTime);
    }

    public static String statusText(int status, boolean expired) {
        if (expired) {
            return "已过期";
        }
        switch (status) {
            case PENDING:
                return "待审核";
            case APPROVED:
                return "已通过";
            case REJECTED:
                return "已驳回";
            case CANCELLED:
                return "已取消";
            case COMPLETED:
                return "已完成";
            default:
                return "未知状态";
        }
    }

    /** 学生端取消按钮可见性：待审核且未结束，或已通过且未开始。 */
    public static boolean canCancel(int status, LocalDateTime startTime, LocalDateTime endTime, LocalDateTime now) {
        if (status == PENDING) {
            return now.isBefore(endTime);
        }
        return status == APPROVED && now.isBefore(startTime);
    }

    /** 管理端审核按钮可见性：待审核且未结束。 */
    public static boolean canAudit(int status, LocalDateTime endTime, LocalDateTime now) {
        return status == PENDING && now.isBefore(endTime);
    }

    private static final class Key {
        private final int status;
        private final Action action;

        private Key(int status, Action action) {
            this.status = status;
            this.action = action;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Key)) {
                return false;
            }
            Key other = (Key) o;
            return status == other.status && action == other.action;
        }

        @Override
        public int hashCode() {
            return 31 * status + (action == null ? 0 : action.hashCode());
        }
    }
}
