package com.you.filter;

import cn.hutool.core.util.StrUtil;
import com.you.entity.SysUser;
import com.you.service.SysUserService;
import com.you.service.impl.UserDetailsServiceImpl;
import com.you.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import javax.annotation.Resource;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Jwt 过滤器
 * @author yyf
 * @version 1.0
 * @date 2023/2/6
 */
public class JwtAuthenticationFilter extends BasicAuthenticationFilter {

    @Resource
    private JwtUtils jwtUtils;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private UserDetailsServiceImpl userDetailsService;

    public JwtAuthenticationFilter(AuthenticationManager authenticationManager) {
        super(authenticationManager);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {

        // 从请求头中获取 JWT token
        String jwt = request.getHeader(jwtUtils.getHeader());

        // 如果请求头中没有 token，直接放行
        if (StrUtil.isBlankOrUndefined(jwt)) {
            chain.doFilter(request, response);
            return;
        }

        // 解析 token，获取 Claims（声明信息）
        Claims claim = jwtUtils.getClaimByToken(jwt);

        // token 格式错误或签名验证失败
        if (claim == null) {
            throw new JwtException("token 异常");
        }

        // 检查 token 是否已过期
        if (jwtUtils.isTokenExpired(claim)) {
            throw new JwtException("token已过期");
        }

        // 从 token 中获取用户名
        String username = claim.getSubject();

        // 根据用户名查询用户信息
        SysUser sysUser = sysUserService.getByUsername(username);

        // 构建认证 Token
        UsernamePasswordAuthenticationToken token
                = new UsernamePasswordAuthenticationToken(username, null, userDetailsService.getUserAuthority(sysUser.getId()));

        // 将认证信息设置到 SecurityContextHolder，Spring Security 会从 SecurityContext 中获取当前用户的认证信息
        SecurityContextHolder.getContext().setAuthentication(token);

        // 继续执行后续过滤器
        chain.doFilter(request, response);
    }
}


