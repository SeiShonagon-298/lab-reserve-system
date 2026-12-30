package com.campus.labreserve.config;

import com.campus.labreserve.common.ErrorCode;
import com.campus.labreserve.common.R;
import com.campus.labreserve.entity.LoginUser;
import com.campus.labreserve.entity.User;
import com.campus.labreserve.mapper.UserMapper;
import com.campus.labreserve.util.SessionUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.URLEncoder;

/**
 * 登录与权限拦截器：
 * 1. 按会话中的 LoginUser 判定登录态，并每次回查账号状态，使禁用即时生效（2.8 节）；
 * 2. 所有 /admin/ 前缀接口仅管理员放行，学生访问按页面/异步差异响应；
 * 3. 管理员不能替学生提交或取消预约。
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {
    private final UserMapper userMapper;
    private final ObjectMapper objectMapper;

    public LoginInterceptor(UserMapper userMapper, ObjectMapper objectMapper) {
        this.userMapper = userMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        HttpSession session = request.getSession(false);
        LoginUser loginUser = session == null ? null : (LoginUser) session.getAttribute(SessionUtil.SESSION_KEY);
        if (loginUser == null) {
            reject(request, response, ErrorCode.NOT_LOGIN, ErrorCode.NOT_LOGIN.getDefaultMsg());
            return false;
        }

        // 每次请求回查账号状态：禁用后已登录会话在下次请求即被拦截
        User dbUser = userMapper.selectById(loginUser.getId());
        if (dbUser == null || !Integer.valueOf(1).equals(dbUser.getStatus())) {
            SessionUtil.clear(session);
            reject(request, response, ErrorCode.ACCOUNT_DISABLED, ErrorCode.ACCOUNT_DISABLED.getDefaultMsg());
            return false;
        }

        String path = request.getRequestURI();
        if (path.startsWith("/admin/") && !loginUser.isAdmin()) {
            reject(request, response, ErrorCode.FORBIDDEN, ErrorCode.FORBIDDEN.getDefaultMsg());
            return false;
        }
        if (loginUser.isAdmin() && (path.equals("/reserve/add") || path.startsWith("/reserve/cancel/"))) {
            reject(request, response, ErrorCode.FORBIDDEN, "管理员不能替学生提交或取消预约");
            return false;
        }
        return true;
    }

    /** 异步请求（X-Requested-With=XMLHttpRequest 或 Accept 含 application/json）返回统一错误码，页面请求重定向登录页并带提示。 */
    private void reject(HttpServletRequest request, HttpServletResponse response, ErrorCode code, String msg) throws Exception {
        if (isAsync(request)) {
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(R.fail(code, msg)));
        } else {
            String url = "/login?error=" + code.getCode();
            if (msg != null && !msg.equals(code.getDefaultMsg())) {
                url += "&msg=" + URLEncoder.encode(msg, "UTF-8");
            }
            response.sendRedirect(url);
        }
    }

    public static boolean isAsync(HttpServletRequest request) {
        String xrw = request.getHeader("X-Requested-With");
        String accept = request.getHeader("Accept");
        return "XMLHttpRequest".equalsIgnoreCase(xrw)
                || (accept != null && accept.toLowerCase().contains("application/json"));
    }
}
