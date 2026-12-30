package com.campus.labreserve.util;

import com.campus.labreserve.common.BizException;
import com.campus.labreserve.common.ErrorCode;
import com.campus.labreserve.entity.LoginUser;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** 会话读写工具，会话中仅保存脱敏 LoginUser。 */
public final class SessionUtil {
    public static final String SESSION_KEY = "LOGIN_USER";

    private SessionUtil() {
    }

    public static HttpServletRequest request() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs == null ? null : attrs.getRequest();
    }

    public static LoginUser get() {
        HttpServletRequest req = request();
        if (req == null) {
            return null;
        }
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object obj = session.getAttribute(SESSION_KEY);
        return obj instanceof LoginUser ? (LoginUser) obj : null;
    }

    public static LoginUser require() {
        LoginUser user = get();
        if (user == null) {
            throw new BizException(ErrorCode.NOT_LOGIN);
        }
        return user;
    }

    public static void set(HttpSession session, LoginUser user) {
        session.setAttribute(SESSION_KEY, user);
    }

    public static void clear(HttpSession session) {
        session.removeAttribute(SESSION_KEY);
        session.invalidate();
    }
}
