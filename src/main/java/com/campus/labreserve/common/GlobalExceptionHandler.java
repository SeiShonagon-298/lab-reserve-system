package com.campus.labreserve.common;

import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * 全局异常处理：所有接口统一返回 R(code, msg, data)。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BizException.class)
    public R handleBiz(BizException e) {
        if (e.getData() != null) {
            return R.failWithData(e.getErrorCode(), e.getMessage(), e.getData());
        }
        return R.fail(e.getErrorCode(), e.getMessage());
    }

    @ExceptionHandler({MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class, IllegalArgumentException.class})
    public R handleParam(Exception e) {
        return R.fail(ErrorCode.PARAM_INVALID, ErrorCode.PARAM_INVALID.getDefaultMsg() + "：" + e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public R handleOther(Exception e, HttpServletRequest request) {
        log.error("请求处理异常 {} {}", request.getMethod(), request.getRequestURI(), e);
        return R.fail(ErrorCode.RETRY_LATER);
    }
}
