package com.vaibhav.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    // Serve uploaded images from the filesystem so the UI can display them
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadDir = System.getProperty("user.dir") + "/uploads/images/";
        registry
            .addResourceHandler("/images/**")
            .addResourceLocations("file:" + uploadDir)
            .setCachePeriod(3600);
    }
}
