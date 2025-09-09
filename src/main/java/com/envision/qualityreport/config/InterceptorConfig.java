package com.envision.qualityreport.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

/**
 * InterceptorConfig
 *
 * @author yangkang
 * @date 2020/2/29
 */
@Configuration
public class InterceptorConfig extends WebMvcConfigurerAdapter {

    private String ALL_PATH = "/**";
    private String STATIC_PATH = "/static/**";
    private String CONFIG_PATH = "/dashboard/config";

    @Autowired
    private SessionInterceptor sessionInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(sessionInterceptor)
                .addPathPatterns(ALL_PATH)
                .excludePathPatterns(CONFIG_PATH, STATIC_PATH)
                ;
    }
}
