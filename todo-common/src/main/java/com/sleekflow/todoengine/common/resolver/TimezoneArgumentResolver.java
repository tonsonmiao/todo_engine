package com.sleekflow.todoengine.common.resolver;

import com.sleekflow.todoengine.common.annotation.UserTimezone;
import com.sleekflow.todoengine.common.interceptor.TimezoneInterceptor;
import com.sleekflow.todoengine.common.util.TimezoneUtil;
import org.springframework.core.MethodParameter;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Argument resolver for @UserTimezone annotation
 * Handles automatic injection of user timezone information into controller methods
 */
@Component
public class TimezoneArgumentResolver implements HandlerMethodArgumentResolver {
    
    /**
     * Check if this resolver supports the given parameter
     * @param parameter Method parameter to check
     * @return true if parameter is annotated with @UserTimezone and is String type
     */
    @Override
    public boolean supportsParameter(@NonNull MethodParameter parameter) {
        return parameter.hasParameterAnnotation(UserTimezone.class) &&
               parameter.getParameterType().equals(String.class);
    }
    
    /**
     * Resolve the timezone argument for the method parameter
     * @param parameter Method parameter
     * @param mavContainer Model and view container
     * @param webRequest Native web request
     * @param binderFactory Web data binder factory
     * @return Resolved timezone string
     * @throws Exception If resolution fails
     */
    @Override
    public Object resolveArgument(@NonNull MethodParameter parameter, 
                                @Nullable ModelAndViewContainer mavContainer,
                                @NonNull NativeWebRequest webRequest, 
                                @Nullable WebDataBinderFactory binderFactory) throws Exception {
        
        UserTimezone annotation = parameter.getParameterAnnotation(UserTimezone.class);
        
        // Get timezone from request attributes (set by interceptor)
        String userTimezone = (String) webRequest.getAttribute(
            TimezoneInterceptor.TIMEZONE_ATTRIBUTE, 
            NativeWebRequest.SCOPE_REQUEST
        );
        
        // Use default if not found
        if (userTimezone == null) {
            userTimezone = annotation != null ? annotation.defaultValue() : TimezoneUtil.DEFAULT_TIMEZONE;
        }
        
        // Validate if required
        if (annotation != null && annotation.required() && !TimezoneUtil.isValidTimezone(userTimezone)) {
            throw new IllegalArgumentException("Valid timezone is required");
        }
        
        return userTimezone;
    }
}
