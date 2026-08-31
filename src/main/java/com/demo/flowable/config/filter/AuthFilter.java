package com.demo.flowable.config.filter;

import com.demo.flowable.common.context.UserContext;
import com.demo.flowable.common.result.R;
import com.demo.flowable.common.result.ResultCode;
import com.demo.flowable.common.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

/**
 * 认证过滤器：解析当前用户并绑定到 {@link ScopedValue} 动态作用域。
 *
 * <p>鉴权要求（{@code app.auth-enabled=true} 时）：/api/** 除 /api/auth/login 外均需有效 JWT，
 * 未认证直接在此过滤器返回统一 401（{@code {code:401,...}}），不再依赖拦截器。</p>
 */
public class AuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;
    private final boolean authEnabled;

    public AuthFilter(JwtUtil jwtUtil, ObjectMapper objectMapper, boolean authEnabled) {
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
        this.authEnabled = authEnabled;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        UserContext.LoginUser user = resolveUser(request);
        if (authEnabled && !isAuthExempt(request) && user == null) {
            writeUnauthorized(response);
            return;
        }
        try {
            if (user != null) {
                UserContext.callWith(user, () -> {
                    chain.doFilter(request, response);
                    return null;
                });
            } else {
                chain.doFilter(request, response);
            }
        } catch (ServletException | IOException e) {
            throw e;
        } catch (Exception e) {
            throw new ServletException("请求处理失败", e);
        }
    }

    /**
     * 免鉴权路径：/api/auth/login 及非 /api/** 路径（actuator、swagger 等）。
     */
    private boolean isAuthExempt(HttpServletRequest request) {
        String path = request.getRequestURI();
        return "/api/auth/login".equals(path) || !path.startsWith("/api/");
    }

    private void writeUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(R.fail(ResultCode.UNAUTHORIZED)));
    }

    private UserContext.LoginUser resolveUser(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                JwtUtil.JwtPayload payload = jwtUtil.parse(header.substring(7));
                return new UserContext.LoginUser(payload.userId(), payload.username());
            } catch (Exception e) {
                // 无效 token：视为未认证
                return null;
            }
        }
        if (authEnabled) {
            return null;
        }
        // demo 模式（auth-enabled=false）：用户取自 X-User-Id 头，默认 admin
        String userId = request.getHeader("X-User-Id");
        if (userId == null || userId.isBlank()) {
            userId = "admin";
        }
        return new UserContext.LoginUser(userId, userId);
    }
}
