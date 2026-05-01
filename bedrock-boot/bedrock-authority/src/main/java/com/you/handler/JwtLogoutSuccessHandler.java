package com.you.handler;

import cn.hutool.json.JSONUtil;
import com.you.common.ResultBean;
import com.you.utils.JwtUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 登出成功处理器
 * @author yyf
 * @version 1.0
 * @date 2023/2/9
 */
@Component
public class JwtLogoutSuccessHandler implements LogoutSuccessHandler {

    @Resource
    private JwtUtils jwtUtils;

    /**
     * 登出成功时的处理逻辑
     * @param request
     * @param response
     * @param authentication
     * @throws IOException
     * @throws ServletException
     */
    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {

        // 清理 Spring Security 上下文
        if (authentication != null) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
        }

        // 设置响应内容类型为 JSON，字符编码为 UTF-8
        response.setContentType("application/json;charset=UTF-8");

        // 获取 Servlet 输出流，用于写入响应数据
        ServletOutputStream outputStream = response.getOutputStream();

        // 清除客户端 JWT token
        response.setHeader(jwtUtils.getHeader(), "");

        // 构建响应对象
        ResultBean result = ResultBean.success("");

        // 将 ResultBean 对象转换为 JSON 字符串后转换为字节数组并写入输出流
        outputStream.write(JSONUtil.toJsonStr(result).getBytes("UTF-8"));

        // 刷新输出流，确保数据真正发送到客户端
        outputStream.flush();

        // 关闭输出流，释放资源
        outputStream.close();
    }
}
