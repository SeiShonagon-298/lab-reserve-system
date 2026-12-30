package com.campus.labreserve.controller;

import com.campus.labreserve.common.BizException;
import com.campus.labreserve.common.ErrorCode;
import com.campus.labreserve.entity.LoginUser;
import com.campus.labreserve.util.SessionUtil;
import org.springframework.beans.factory.annotation.Value;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** 控制器公共参数处理。 */
public abstract class BaseController {
    @Value("${app.default-page-size:10}")
    private int defaultPageSize;

    protected LoginUser current() {
        return SessionUtil.require();
    }

    protected long page(Long page) {
        return page == null || page < 1 ? 1 : page;
    }

    protected long size(Long size) {
        if (size == null || size < 1) {
            return defaultPageSize;
        }
        return Math.min(size, 100);
    }

    protected LocalDate parseDate(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new BizException(ErrorCode.PARAM_INVALID, "日期格式应为 yyyy-MM-dd");
        }
    }
}
