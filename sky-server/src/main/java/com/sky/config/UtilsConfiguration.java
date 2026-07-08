package com.sky.config;

import com.sky.properties.AliOssProperties;
import com.sky.utils.AliOssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@EnableConfigurationProperties(AliOssProperties.class)
public class UtilsConfiguration {

    @Autowired
    private AliOssProperties aliOssProperties;

    @Bean
    @ConditionalOnMissingBean
    public AliOssUtil Alimaker() {
        // AliOssUtil 是上传图片到阿里云 OSS 的工具类。
        // 这里使用 @ConditionalOnMissingBean，是为了避免以后测试或其它配置类已经提供 AliOssUtil 时重复创建 Bean。
        // 日志只打印 endpoint 和 bucket，不打印 accessKeySecret，避免把密钥写进控制台。
        log.info("AliOssUtil creating, endpoint={}, bucket={}",
                aliOssProperties.getEndpoint(), aliOssProperties.getBucketName());
        return new AliOssUtil(
                aliOssProperties.getEndpoint(),
                aliOssProperties.getAccessKeyId(),
                aliOssProperties.getAccessKeySecret(),
                aliOssProperties.getBucketName()
        );
    }
}
