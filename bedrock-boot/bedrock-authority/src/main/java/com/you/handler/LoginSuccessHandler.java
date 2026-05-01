package com.you.handler;

import cn.hutool.json.JSONUtil;
import com.you.common.ResultBean;
import com.you.utils.JwtUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 登录成功处理器
 * @author yyf
 * @version 1.0
 * @date 2023/2/6
 */
@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    @Resource
    private JwtUtils jwtUtils;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {

        // 设置响应内容类型为 JSON，字符编码为 UTF-8
        response.setContentType("application/json;charset=UTF-8");

        // 获取 Servlet 输出流，用于写入响应数据
        ServletOutputStream outputStream = response.getOutputStream();

        // 调用 JWT 工具类生成 token
        String jwt = jwtUtils.generateToken(authentication.getName());

        // 将生成的 JWT token 设置到响应头中
        response.setHeader(jwtUtils.getHeader(), jwt);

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
