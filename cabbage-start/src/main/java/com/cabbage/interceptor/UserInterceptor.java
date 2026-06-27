package com.cabbage.interceptor;

import com.cabbage.dal.entity.User;
import com.cabbage.dal.mapper.UserMapper;
import com.cabbage.service.exception.LoginException;
import com.cabbage.service.context.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserInterceptor implements HandlerInterceptor {

    private static final String HEADER_USER_ID = "X-USER-ID";

    private final UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String userIdStr = request.getHeader(HEADER_USER_ID);
        if (userIdStr == null || userIdStr.isBlank()) {
            throw new LoginException("用户ID不能为空");
        }

        try {
            Long userId = Long.parseLong(userIdStr);
            User user = userMapper.selectById(userId);
            if (user != null) {
                UserContext.set(user);
                log.debug("用户上下文已设置: userId={}, username={}", user.getId(), user.getUsername());
            } else {
                log.warn("X-USER-ID={} 对应的用户不存在", userIdStr);
            }
        } catch (NumberFormatException e) {
            log.warn("X-USER-ID 格式错误: {}", userIdStr);
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 请求结束后清除 ThreadLocal，防止内存泄漏
        UserContext.clear();
    }
}
