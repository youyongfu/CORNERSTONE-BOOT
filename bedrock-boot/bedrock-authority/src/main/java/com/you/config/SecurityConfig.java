package com.you.config;

import com.you.filter.CaptchaFilter;
import com.you.filter.JwtAuthenticationFilter;
import com.you.handler.*;
import com.you.service.impl.UserDetailsServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.annotation.Resource;

/**
 * Spring Security 配置类
 * @author yyf
 * @version 1.0
 * @date 2023/2/3
 */
@Configuration
@EnableWebSecurity                                        // 启用web安全
@EnableGlobalMethodSecurity(prePostEnabled = true)        // 开启 spring 方法级安全,prePostEnabled = true 会解锁 @PreAuthorize(在方法执行前进行验证) 和 @PostAuthorize(在方法执行后进行验证)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Resource
    private LoginSuccessHandler loginSuccessHandler;
    @Resource
    private LoginFailureHandler loginFailureHandler;
    @Resource
    private JwtLogoutSuccessHandler jwtLogoutSuccessHandler;
    @Resource
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    @Resource
    private JwtAccessDeniedHandler jwtAccessDeniedHandler;
    @Resource
    private CaptchaFilter captchaFilter;
    @Resource
    private UserDetailsServiceImpl userDetailsService;


    /**
     * 注册 JWT 过滤器
     * 负责验证请求中的 JWT token，并设置认证信息
     * @return
     * @throws Exception
     */
    @Bean
    JwtAuthenticationFilter jwtAuthenticationFilter() throws Exception {
        // 创建 JWT 过滤器，传入 authenticationManager（认证管理器）
        JwtAuthenticationFilter jwtAuthenticationFilter = new JwtAuthenticationFilter(authenticationManager());
        return jwtAuthenticationFilter;
    }

    // 白名单 URL 列表：不需要认证即可访问
    private static final String[] URL_WHITELIST = {
            "/captcha",                 // 验证码获取接口
            "/login",                   // 登录接口
            "/webjars/**",              // WebJars 静态资源
            "/swagger-resources/**",    // Swagger 文档资源
            "/v2/**",                   // Swagger API 文档 v2 版本
            "/doc.html",                // Swagger 增强文档页面
            "/api/**"                   // API 接口
    };

    /**
     * 配置 HTTP 安全策略
     * @param http
     * @throws Exception
     */
    protected void configure(HttpSecurity http) throws Exception {

        http.
                // 启用跨域资源共享（CORS）配置
                cors().and().
                // 禁用跨站请求伪造（CSRF）防护，使用 JWT 无状态 token，不需要 CSRF
                csrf().disable()

                // 登录配置
                // 启用表单登录
                .formLogin()
                // 登录成功时的处理器
                .successHandler(loginSuccessHandler)
                // 登录失败时的处理器
                .failureHandler(loginFailureHandler)

                //登出操作
                .and()
                // 启用登出功能
                .logout()
                // 登出成功处理器
                .logoutSuccessHandler(jwtLogoutSuccessHandler)

                // 禁用 session
                .and()
                // 配置会话管理
                .sessionManagement()
                // 设置为无状态模式，不创建 Session，完全依赖 JWT
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)

                // 请求授权配置
                .and()
                // 配置请求的授权规则
                .authorizeRequests()
                // 白名单 URL 允许所有用户访问（无需认证）
                .antMatchers(URL_WHITELIST).permitAll()
                // 除白名单外的所有请求都需要认证
                .anyRequest().authenticated()

                // 异常处理配置
                .and()
                // 配置异常处理
                .exceptionHandling()
                // 认证失败时的入口点
                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                // 权限不足处理器
                .accessDeniedHandler(jwtAccessDeniedHandler)

                // 自定义过滤器配置
                .and()
                // 添加 JWT 认证过滤器
                .addFilter(jwtAuthenticationFilter())
                // 添加验证码过滤器
                .addFilterBefore(captchaFilter, UsernamePasswordAuthenticationFilter.class)
        ;

    }

    /**
     * 配置认证管理器
     * 告诉 Spring Security 使用哪个 UserDetailsService 来加载用户信息
     * Spring Security 会自动使用配置的 PasswordEncoder 进行密码比对
     * @param auth
     * @throws Exception
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService);
    }
}
