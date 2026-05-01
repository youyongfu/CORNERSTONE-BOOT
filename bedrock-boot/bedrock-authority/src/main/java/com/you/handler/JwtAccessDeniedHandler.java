package com.you.handler;

import cn.hutool.json.JSONUtil;
import com.you.common.ResultBean;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 权限不足处理器
 * @author yyf
 * @version 1.0
 * @date 2023/2/6
 */
@Component
public class JwtAccessDeniedHandler implements AccessDeniedHandler {

    /**
     * 处理已认证但权限不足的请求
     * @param request
     * @param response
     * @param accessDeniedException
     * @throws IOException
     * @throws ServletException
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {

        // 设置响应内容类型为 JSON，字符编码为 UTF-8
        response.setContentType("application/json;charset=UTF-8");

        // 设置 HTTP 状态码为 403 Forbidden（禁止访问）
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);

        // 获取 Servlet 输出流，用于写入响应数据
        ServletOutputStream outputStream = response.getOutputStream();

        // 构建失败响应对象
        ResultBean result = ResultBean.fail(accessDeniedException.getMessage());

        // 将 ResultBean 对象转换为 JSON 字符串后转换为字节数组并写入输出流
        outputStream.write(JSONUtil.toJsonStr(result).getBytes("UTF-8"));

        // 刷新输出流，确保数据真正发送到客户端
        outputStream.flush();

        // 关闭输出流，释放资源
        outputStream.close();
    }
}
