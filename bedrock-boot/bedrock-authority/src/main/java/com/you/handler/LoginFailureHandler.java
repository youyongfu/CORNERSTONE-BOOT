package com.you.handler;

import cn.hutool.json.JSONUtil;
import com.you.common.ResultBean;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 登录失败处理器
 * @author yyf
 * @version 1.0
 * @date 2023/2/6
 */
@Component
public class LoginFailureHandler implements AuthenticationFailureHandler {

    /**
     * 处理登录失败的回调方法
     * @param request
     * @param response
     * @param exception
     * @throws IOException
     * @throws ServletException
     */
    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {

        // 设置响应内容类型为 JSON，字符编码为 UTF-8
        response.setContentType("application/json;charset=UTF-8");

        // 获取 Servlet 输出流，用于写入响应数据
        ServletOutputStream outputStream = response.getOutputStream();

        // 获取原始异常信息
        String message = exception.getMessage();

        // 针对 BadCredentialsException 特殊处理（密码错误或用户名不存在）
        if(exception instanceof BadCredentialsException){
            message = "用户名或密码不正确";
        }

        // 构建失败响应对象
        ResultBean result = ResultBean.fail(message);

        // 将 ResultBean 对象转换为 JSON 字符串后转换为字节数组并写入输出流
        outputStream.write(JSONUtil.toJsonStr(result).getBytes("UTF-8"));

        // 刷新输出流，确保数据真正发送到客户端
        outputStream.flush();

        // 关闭输出流，释放资源
        outputStream.close();
    }
}
