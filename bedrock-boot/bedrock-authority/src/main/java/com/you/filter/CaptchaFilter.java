package com.you.filter;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.you.constant.RedisConstant;
import com.you.exception.CaptchaException;
import com.you.handler.LoginFailureHandler;
import com.you.utils.RedisUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.annotation.Resource;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 验证码过滤器
 * @author yyf
 * @version 1.0
 * @date 2023/2/6
 */
@Component
public class CaptchaFilter extends OncePerRequestFilter {

    @Resource
    private LoginFailureHandler loginFailureHandler;
    @Resource
    private RedisUtils redisUtils;


    /**
     * 过滤器的核心方法，每个请求都会经过这里
     * @param httpServletRequest
     * @param httpServletResponse
     * @param filterChain
     * @throws ServletException
     * @throws IOException
     */
    @Override
    protected void doFilterInternal(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, FilterChain filterChain) throws ServletException, IOException {

        // 获取当前请求的 URI
        String url = httpServletRequest.getRequestURI();

        // 判断是否为登录请求：路径是 "/login" 并且请求方法是 "POST"
        if ("/login".equals(url) && httpServletRequest.getMethod().equals("POST")) {
            try{
                // 调用验证方法，校验验证码
                validate(httpServletRequest);
            } catch (CaptchaException e) {
                // 验证码校验失败（错误或过期），交给登录失败处理器，统一处理失败响应
                loginFailureHandler.onAuthenticationFailure(httpServletRequest, httpServletResponse, e);
            }
        }

        // 继续执行后续过滤器
        filterChain.doFilter(httpServletRequest, httpServletResponse);
    }

    /**
     * 校验验证码逻辑
     * @param httpServletRequest
     */
    private void validate(HttpServletRequest httpServletRequest) {

        // 从请求参数中获取用户输入的验证码
        String code = httpServletRequest.getParameter("captcha");
        // 从请求参数中获取验证码的 token（唯一标识）
        String key = httpServletRequest.getParameter("token");

        // 验证码校验：用户输入的验证码和 token 都不能为空
        if (StringUtils.isBlank(code) || StringUtils.isBlank(key)) {
            throw new CaptchaException("验证码错误");
        }

        // 比对用户输入的验证码和 Redis 中存储的验证码
        if (!code.equals(redisUtils.hget(RedisConstant.CAPTCHA_KEY, key))) {
            throw new CaptchaException("验证码错误");
        }

        // 验证码使用成功，立即从 Redis 中删除
        redisUtils.hdel(RedisConstant.CAPTCHA_KEY, key);
    }
}

