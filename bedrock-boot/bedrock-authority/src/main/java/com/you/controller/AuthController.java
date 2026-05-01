package com.you.controller;

import cn.hutool.core.map.MapUtil;
import com.google.code.kaptcha.Producer;
import com.you.common.ResultBean;
import com.you.constant.RedisConstant;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.UUID;

@Tag(name = "权限控制层")
@RestController
public class AuthController extends BaseController{

    @Resource
    private Producer producer;

    /**
     * 获取验证码信息
     * 生成图形验证码，返回给前端用于登录验证
     * @return
     */
    @Operation(description = "获取验证码信息")
    @GetMapping("/captcha")
    public ResultBean captcha() throws IOException {

        // 生成唯一标识符作为验证码的存储 key
        String key = UUID.randomUUID().toString();

        // 根据 KaptchaConfig 中的配置生成验证码字符串
        String code = producer.createText();

        // 根据验证码文本生成对应的图片对象
        BufferedImage bufferedImage = producer.createImage(code);

        // 创建字节数组输出流，用于临时存储图片数据
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

        // 将图片写入到字节输出流中，格式为 JPEG
        ImageIO.write(bufferedImage,"jpg", byteArrayOutputStream);

        // 将字节数组编码为 Base64 字符串，并拼接前缀
        String str = "data:image/jpeg;base64,";
        String base64Img = str + Base64.getEncoder().encodeToString((byteArrayOutputStream.toByteArray()));

        // 存储验证码到 Redis, 验证码有效期 120 秒
        redisUtils.hset(RedisConstant.CAPTCHA_KEY, key, code,120);

        return ResultBean.success(MapUtil.builder().put("token", key).put("captchaImg", base64Img).build());
    }
}
