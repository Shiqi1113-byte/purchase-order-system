package com.jlu.interceptor;

import com.jlu.common.BusinessException;
import com.jlu.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    // preHandle 方法会在请求到达 Controller 之前执行
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // 1. 按照业界标准，前端端应该把 token 放在请求头的 "Authorization" 字段里带过来
        String token = request.getHeader("Authorization");

        // 2. 如果没带 token（空或者 null），直接抛出异常，阻止请求往下走
        if (!StringUtils.hasLength(token)) {
            throw new BusinessException(100,"未提供通行证，拒绝访问！");
        }

        try {
            // 3. 调用我们刚才写的验钞机去验证
            JwtUtil.parseToken(token);

            // 4. 如果没有报错，说明 token 没问题，返回 true 代表放行
            return true;

        } catch (Exception e) {
            // 5. 如果 parseToken 抛出了异常（说明 token 被篡改或者过期了），走到这里拦截
            throw new BusinessException(100,"通行证无效或已过期，请重新登录！");
        }
    }
}