package com.gec.bookwiki.interceptor;

import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;

/**
 * 管理员拦截器：登录拦截器之后执行，只有 role=admin 的用户才能调用管理端接口。
 * 说明：前端隐藏入口只是体验，真正的权限必须由服务端兜底，否则直接调接口就能越权。
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {

    private static final Logger LOG = LoggerFactory.getLogger(AdminInterceptor.class);

    private static final String ROLE_ADMIN = "admin";

    @Resource
    private RedisTemplate redisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String token = request.getHeader("token");
        Object cached = token == null ? null : redisTemplate.opsForValue().get(token);
        if (cached == null) {
            writeForbidden(response, "请先登录");
            return false;
        }
        JSONObject user = JSONObject.parseObject(cached.toString());
        String role = user.getString("role");
        if (!ROLE_ADMIN.equals(role)) {
            LOG.warn("越权访问被拦截，loginName={}, path={}", user.getString("loginName"), request.getRequestURI());
            writeForbidden(response, "没有权限：该操作仅管理员可用");
            return false;
        }
        return true;
    }

    private void writeForbidden(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter writer = response.getWriter();
        writer.write("{\"success\":false,\"message\":\"" + message + "\",\"content\":null}");
        writer.flush();
    }
}
