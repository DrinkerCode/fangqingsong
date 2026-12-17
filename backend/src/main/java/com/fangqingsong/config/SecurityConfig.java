package com.fangqingsong.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 配置类 - 完全禁用 Spring Security
 * 因为项目使用自定义的 AuthInterceptor 进行认证
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())  // 禁用 CSRF
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()   // 允许所有请求
            )
            .cors(cors -> cors.configure(http));  // 启用 CORS
        
        return http.build();
    }
}
