package com.campus.labreserve.common;

/**
 * 业务错误码，与需求设计文档表14逐条对应。
 */
public enum ErrorCode {
    SUCCESS(0, "成功"),
    PARAM_INVALID(1001, "参数校验失败"),
    NOT_LOGIN(1002, "未登录或会话失效"),
    FORBIDDEN(1003, "无访问权限"),
    LOGIN_FAILED(2001, "账号或密码错误"),
    ACCOUNT_DISABLED(2002, "账号已被禁用"),
    USERNAME_EXISTS(2003, "账号已存在"),
    TIME_CONFLICT(3001, "时段已被预约"),
    TIME_INVALID(3002, "时间段不合法"),
    LAB_DISABLED(3003, "实验室已停用"),
    STATE_INVALID(3004, "状态不允许该操作"),
    RESERVE_NOT_FOUND(3005, "预约不存在"),
    RETRY_LATER(3006, "请求处理失败，可重试"),
    LAB_HAS_ACTIVE_RESERVE(3007, "实验室存在有效预约，禁止删除");

    private final int code;
    private final String defaultMsg;

    ErrorCode(int code, String defaultMsg) {
        this.code = code;
        this.defaultMsg = defaultMsg;
    }

    public int getCode() {
        return code;
    }

    public String getDefaultMsg() {
        return defaultMsg;
    }
}
