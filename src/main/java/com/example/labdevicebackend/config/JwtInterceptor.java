package com.example.labdevicebackend.config;

import com.example.labdevicebackend.annotation.RequireRole;
import com.example.labdevicebackend.common.BusinessException;
import com.example.labdevicebackend.common.ResultCode;
import com.example.labdevicebackend.entity.User;
import com.example.labdevicebackend.mapper.UserMapper;
import com.example.labdevicebackend.utils.JwtUtils;
import com.example.labdevicebackend.utils.UserContext;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT 认证拦截器：
 * 1. 从请求头解析令牌
 * 2. 校验令牌合法性与有效期
 * 3. 校验用户存在且未被禁用
 * 4. 将当前用户写入 UserContext 供业务层使用
 */
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;
    private final UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 放行 OPTIONS 预检请求（CORS）
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("Authorization");
        if (token == null || token.isBlank()) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "未登录，请先登录");
        }
        // 兼容 "Bearer xxx" 格式
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        try {
            Claims claims = jwtUtils.parseToken(token);
            Long userId = claims.get("userId", Long.class);
            User user = userMapper.selectById(userId);
            if (user == null) {
                throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "用户不存在");
            }
            if (user.getStatus() != null && user.getStatus() == 0) {
                throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "账号已被禁用，请联系管理员");
            }
            UserContext.set(user);
            // 角色权限校验：检查 @RequireRole 注解，防止越权访问
            checkRole(handler, user.getRole());
            return true;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "登录已过期或令牌无效，请重新登录");
        }
    }

    /**
     * 校验当前用户角色是否满足 @RequireRole 注解要求
     */
    private void checkRole(Object handler, Integer role) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return;
        }
        // 方法上的注解优先于类上的注解
        RequireRole annotation = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (annotation == null) {
            annotation = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (annotation == null) {
            return;
        }
        for (int allowed : annotation.value()) {
            if (role != null && role == allowed) {
                return;
            }
        }
        throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "无权限访问该接口");
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 请求结束清理 ThreadLocal
        UserContext.clear();
    }
}
