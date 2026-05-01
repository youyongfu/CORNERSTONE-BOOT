package com.you.utils;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.ServiceException;
import com.aliyun.oss.model.GeneratePresignedUrlRequest;
import com.aliyun.oss.model.ObjectMetadata;
import com.you.constant.OssConstant;
import com.you.entity.SysUploadFile;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 文件上传工具类
 * @author yyf
 * @version 1.0
 * @date 2023/2/24
 */
@Data
@Component
@ConfigurationProperties(prefix = "oss")
public class OssUtils {

    // OSS 访问域名
    private String host;

    // 存储桶名称
    private String bucketName;

    // OSS 服务端点
    private String endpoint;

    // 阿里云 AccessKey ID
    private String accessKeyId;

    // 阿里云 AccessKey Secret
    private String accessKeySecret;

    /**
     * 上传文件到 OSS
     * @param file
     * @return
     */
    public SysUploadFile upload(String classify, MultipartFile file) {

        // 检查文件是否为空
        if (file.isEmpty()) {
            throw new ServiceException("上传文件不能为空");
        }

        // 检查文件大小是否超过限制（默认 10MB）
        if (!checkFileSize(file.getSize(), OssConstant.LEN, OssConstant.UNIT_M)) {
            throw new ServiceException("上传文件大小不能超过10M");
        }

        // 使用 OSSClientBuilder 构建 OSS 客户端实例。
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        try {
            // 获取原始文件名（包含扩展名）
            String fileName = file.getOriginalFilename();

            // 创建对象元数据（用于设置文件属性）
            ObjectMetadata objectMetadata = new ObjectMetadata();

            // 生成按日期分类的存储路径
            String date = new SimpleDateFormat("yyyyMMdd").format(new Date());
            fileName = classify + "/" + date + "/" + fileName;

            // 调用oss的方法实现长传 第一个参数 bucketName,第二个参数 上传到oss的文件路径和文件名称
            ossClient.putObject(bucketName, fileName, new ByteArrayInputStream(file.getBytes()), objectMetadata);

            // 关闭OSSClient。
            ossClient.shutdown();

            // 设置文件内联显示（在浏览器中直接预览）
            String attachment = "?response-content-disposition=inline";

            //  URL 编码处理（处理特殊字符）
            String attachmentEncoder = encoder(attachment);

            // 拼接文件完整路径
            String newFileName = fileName + attachment;

            // 生成预签名 URL（带过期时间的临时访问链接）
            GeneratePresignedUrlRequest generatePresignedUrlRequest = new GeneratePresignedUrlRequest(bucketName, newFileName);

            // 设置 URL 有效期为 30 年（946080000 秒）
            Date expiration = new Date(System.currentTimeMillis() + 946080000 * 1000);
            generatePresignedUrlRequest.setExpiration(expiration);

            // 生成最终访问 URL（替换编码后的特殊字符）
            String url = ossClient.generatePresignedUrl(generatePresignedUrlRequest).toString().replace(attachmentEncoder + "?", attachment + "&");

            SysUploadFile sysUploadFile = new SysUploadFile();
            sysUploadFile.setUrl(url);
            sysUploadFile.setFoldName(fileName);
            return sysUploadFile;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * URL 编码处理
     * 将字符串进行 UTF-8 编码，并替换特殊字符
     * @param s
     * @return
     * @throws UnsupportedEncodingException
     */
    private String encoder(String s) throws UnsupportedEncodingException {
        String encoder = URLEncoder.encode(s, "UTF-8");
        encoder = encoder.replaceAll("\\+", "%20");
        encoder = encoder.replaceAll("\\*", "%2A");
        return encoder;
    }

    /**
     * 校验文件大小
     * @param len
     * @param size
     * @param unit
     * @return
     */
    public boolean checkFileSize(Long len, int size, String unit) {
        double fileSize = 0;
        if (OssConstant.UNIT_B.equals(unit.toUpperCase())) {
            fileSize = (double) len;
        } else if (OssConstant.UNIT_K.equals(unit.toUpperCase())) {
            fileSize = (double) len / 1024;
        } else if (OssConstant.UNIT_M.equals(unit.toUpperCase())) {
            fileSize = (double) len / 1048576;
        } else if (OssConstant.UNIT_G.equals(unit.toUpperCase())) {
            fileSize = (double) len / 1073741824;
        }
        if (fileSize > size) {
            return false;
        }
        return true;
    }

    /**
     * 根据文件扩展名获取 Content-Type
     * 用于设置文件的 MIME 类型，使浏览器能正确识别和显示
     * @param FilenameExtension
     * @return
     */
    public static String getcontentType(String FilenameExtension) {
        if (FilenameExtension.equalsIgnoreCase(".bmp")) {
            return "image/bmp";
        }
        if (FilenameExtension.equalsIgnoreCase(".gif")) {
            return "image/gif";
        }
        if (FilenameExtension.equalsIgnoreCase(".jpeg") ||
                FilenameExtension.equalsIgnoreCase(".jpg") ||
                FilenameExtension.equalsIgnoreCase(".png")) {
            return "image/jpg";
        }
        if (FilenameExtension.equalsIgnoreCase(".html")) {
            return "text/html";
        }
        if (FilenameExtension.equalsIgnoreCase(".txt")) {
            return "text/plain";
        }
        if (FilenameExtension.equalsIgnoreCase(".vsd")) {
            return "application/vnd.visio";
        }
        if (FilenameExtension.equalsIgnoreCase(".pptx") ||
                FilenameExtension.equalsIgnoreCase(".ppt")) {
            return "application/vnd.ms-powerpoint";
        }
        if (FilenameExtension.equalsIgnoreCase(".docx") ||
                FilenameExtension.equalsIgnoreCase(".doc")) {
            return "application/msword";
        }
        if (FilenameExtension.equalsIgnoreCase(".xml")) {
            return "text/xml";
        }
        return "image/jpg";
    }
}

