package com.campus.labreserve.common;

import java.util.HashMap;
import java.util.Map;

/**
 * 统一返回体：code / msg / data。
 */
public class R {
    private int code;
    private String msg;
    private Object data;

    public R() {
    }

    public R(int code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static R ok() {
        return new R(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getDefaultMsg(), null);
    }

    public static R ok(Object data) {
        return new R(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getDefaultMsg(), data);
    }

    public static R ok(String msg, Object data) {
        return new R(ErrorCode.SUCCESS.getCode(), msg, data);
    }

    public static R fail(ErrorCode errorCode) {
        return new R(errorCode.getCode(), errorCode.getDefaultMsg(), null);
    }

    public static R fail(ErrorCode errorCode, String msg) {
        return new R(errorCode.getCode(), msg, null);
    }

    public static R fail(int code, String msg) {
        return new R(code, msg, null);
    }

    /** 构造带附加信息的失败响应，例如冲突时返回冲突时段。 */
    public static R failWithData(ErrorCode errorCode, String msg, Object data) {
        return new R(errorCode.getCode(), msg, data);
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    /** 分页数据统一结构：records / total / page / size。 */
    public static Map<String, Object> page(java.util.List<?> records, long total, long page, long size) {
        Map<String, Object> map = new HashMap<>(4);
        map.put("records", records);
        map.put("total", total);
        map.put("page", page);
        map.put("size", size);
        return map;
    }
}
