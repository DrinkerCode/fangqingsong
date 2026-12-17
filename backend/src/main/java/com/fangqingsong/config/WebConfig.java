package com.fangqingsong.config;

import com.fangqingsong.interceptor.AuthInterceptor;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;



@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Resource
    private AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 启用身份验证拦截器
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                    "/api/auth/login",
                    "/api/auth/register",
                    "/api/auth/wechat-login",
                    "/api/music/**"
                );
    }

    /**
     * 添加 CORS 跨域配置
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*") // 允许所有来源
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // 允许的请求方法
                .allowedHeaders("*") // 允许的请求头
                .allowCredentials(true) // 允许携带 cookie
                .maxAge(3600); // 预检请求的有效期
    }

    /**
     * 添加静态资源映射（图片上传目录）
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 生产环境：映射 /uploads/** 到服务器的 /www/wwwroot/uploads/
        // 开发环境：映射到项目根目录的 uploads/
        // 如果都不行，映射到系统临时目录
        String uploadPath = System.getProperty("user.dir") + "/uploads/";
        java.nio.file.Path uploadDir = java.nio.file.Paths.get(uploadPath);
        
        // 检查目录是否存在且可写
        if (!java.nio.file.Files.exists(uploadDir) || !java.nio.file.Files.isWritable(uploadDir)) {
            // 使用系统临时目录作为后备
            String tempPath = System.getProperty("java.io.tmpdir") + "/uploads/";
            uploadDir = java.nio.file.Paths.get(tempPath);
            if (!java.nio.file.Files.exists(uploadDir)) {
                try {
                    java.nio.file.Files.createDirectories(uploadDir);
                } catch (Exception e) {
                    System.err.println("⚠️ 无法创建临时上传目录：" + e.getMessage());
                }
            }
            System.out.println("⚠️ 使用系统临时目录：" + tempPath);
        }
        
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadDir.toAbsolutePath() + "/");
        
        System.out.println("✅ 静态资源配置完成");
        System.out.println("📁 图片访问路径：http://localhost:8585/uploads/xxx.jpg");
        System.out.println("📂 实际存储位置：" + uploadDir.toAbsolutePath());
    }

}