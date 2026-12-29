package com.music.platform.interceptor;

import com.music.platform.common.BusinessException;
import com.music.platform.common.ResultCode;
import com.music.platform.common.UserContext;
import com.music.platform.common.constant.BizConstants;
import com.music.platform.entity.User;
import com.music.platform.mapper.UserMapper;
import com.music.platform.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String ADMIN_PATH_PREFIX = "/api/admin/";
    private static final String MUSICIAN_PATH_PREFIX = "/api/musician/";
    private static final String USER_PATH_PREFIX = "/api/user/";
    private static final String PUBLIC_PATH_PREFIX = "/api/public/";

    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String requestUri = request.getRequestURI();
        boolean publicPath = requestUri.startsWith(PUBLIC_PATH_PREFIX);

        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            if (publicPath) {
                return true;
            }
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        String token = authorization.substring(BEARER_PREFIX.length()).trim();
        Claims claims;
        try {
            claims = jwtUtil.parseToken(token);
        } catch (Exception e) {
            if (publicPath) {
                return true;
            }
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        Long userId;
        try {
            userId = Long.valueOf(claims.getSubject());
        } catch (NumberFormatException e) {
            if (publicPath) {
                return true;
            }
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        User user = userMapper.selectById(userId);
        if (user == null || !BizConstants.STATUS_ACTIVE.equals(user.getStatus())) {
            if (publicPath) {
                return true;
            }
            throw new BusinessException(ResultCode.UNAUTHORIZED, "账户不存在或已被禁用");
        }

        // 角色、用户名一律以数据库最新值为准，不信任 Token 中的历史声明
        String username = user.getUsername();
        String role = user.getRole();

        if (requestUri.startsWith(ADMIN_PATH_PREFIX) && !BizConstants.ROLE_ADMIN.equals(role)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        if (requestUri.startsWith(MUSICIAN_PATH_PREFIX)
                && !BizConstants.ROLE_MUSICIAN.equals(role)
                && !BizConstants.ROLE_ADMIN.equals(role)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "仅认证音乐人可访问");
        }
        // 游客只读：可访问公开接口（浏览、试听、查看评论等），所有 /api/user/** 个人功能一律拦截
        if (BizConstants.ROLE_GUEST.equals(role) && requestUri.startsWith(USER_PATH_PREFIX)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "游客模式仅支持浏览与试听，请登录正式账号后使用该功能");
        }

        UserContext.set(userId, username, role);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}
