package com.sleekflow.todoengine.config;

import com.sleekflow.todoengine.common.interceptor.TimezoneInterceptor;
import com.sleekflow.todoengine.common.resolver.TimezoneArgumentResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Web configuration for timezone support
 * Configures timezone interceptor and argument resolver for the TODOs Engine application
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    /** Timezone interceptor for handling timezone information */
    @Autowired
    private TimezoneInterceptor timezoneInterceptor;
    
    /** Timezone argument resolver for method parameters */
    @Autowired
    private TimezoneArgumentResolver timezoneArgumentResolver;
    
    /**
     * Add timezone interceptor to the registry
     * @param registry Interceptor registry
     */
    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry) {
        registry.addInterceptor(timezoneInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/swagger-ui/**", "/v3/api-docs/**", "/actuator/**");
    }
    
    /**
     * Add timezone argument resolver to the registry
     * @param resolvers List of argument resolvers
     */
    @Override
    public void addArgumentResolvers(@NonNull List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(timezoneArgumentResolver);
    }
}
