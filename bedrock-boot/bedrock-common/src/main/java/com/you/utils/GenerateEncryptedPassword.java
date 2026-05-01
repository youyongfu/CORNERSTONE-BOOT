package com.you.utils;

import org.jasypt.encryption.pbe.PooledPBEStringEncryptor;
import org.jasypt.encryption.pbe.config.SimpleStringPBEConfig;

/**
 * 加密密码生成类
 */
public class GenerateEncryptedPassword {
    public static void main(String[] args) {
        // 从环境变量读取加密密钥
        String jasyptPassword = System.getenv("JASYPT_PASSWORD");

        PooledPBEStringEncryptor encryptor = new PooledPBEStringEncryptor();
        SimpleStringPBEConfig config = new SimpleStringPBEConfig();
        config.setPassword(jasyptPassword);                              // 加密密钥
        config.setAlgorithm("PBEWithMD5AndTripleDES");
        config.setKeyObtentionIterations("10000");
        config.setPoolSize("2");
        config.setProviderName(null);
        config.setSaltGeneratorClassName("org.jasypt.salt.RandomSaltGenerator");
        config.setIvGeneratorClassName("org.jasypt.iv.RandomIvGenerator");
        config.setStringOutputType("base64");
        encryptor.setConfig(config);

        String password = "123456";                                     // 真实密码
        String encrypted = encryptor.encrypt(password);
        System.out.println("ENC(" + encrypted + ")");
    }
}
