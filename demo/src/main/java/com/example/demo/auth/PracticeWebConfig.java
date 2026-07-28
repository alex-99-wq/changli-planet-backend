package com.example.demo.auth;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class PracticeWebConfig implements WebMvcConfigurer {

    private final PracticeTokenInterceptor practiceTokenInterceptor;

    public PracticeWebConfig(PracticeTokenInterceptor practiceTokenInterceptor) {
        this.practiceTokenInterceptor = practiceTokenInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(practiceTokenInterceptor)
                .addPathPatterns("/practice/**")
                .excludePathPatterns("/practice/auth/login");
    }
}
