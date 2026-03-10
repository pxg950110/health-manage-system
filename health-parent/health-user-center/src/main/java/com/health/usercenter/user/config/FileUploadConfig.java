package com.health.usercenter.user.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * 文件上传配置
 */
@Configuration
public class FileUploadConfig implements WebMvcConfigurer {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${file.upload-path-prefix:/api/files}")
    private String uploadPathPrefix;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 确保上传目录存在
        File uploadDirectory = new File(uploadDir);
        if (!uploadDirectory.exists()) {
            uploadDirectory.mkdirs();
        }

        // 配置静态资源映射，使上传的文件可以通过HTTP访问
        registry.addResourceHandler(uploadPathPrefix + "/**")
                .addResourceLocations("file:" + uploadDir + "/");
    }

    public String getUploadDir() {
        return uploadDir;
    }

    public String getUploadPathPrefix() {
        return uploadPathPrefix;
    }
}

