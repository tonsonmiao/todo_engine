package com.sleekflow.todoengine.config;

import com.sleekflow.todoengine.common.interceptor.TimezoneInterceptor;
import com.sleekflow.todoengine.common.resolver.TimezoneArgumentResolver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistration;

import java.util.List;

import static org.mockito.Mockito.*;

/**
 * WebConfig unit tests
 */
@ExtendWith(MockitoExtension.class)
class WebConfigTest {

    @Mock
    private TimezoneInterceptor timezoneInterceptor;

    @Mock
    private TimezoneArgumentResolver timezoneArgumentResolver;

    @InjectMocks
    private WebConfig webConfig;

    @Test
    void addInterceptors_ShouldAddTimezoneInterceptor() {
        // Given
        InterceptorRegistry registry = mock(InterceptorRegistry.class);
        InterceptorRegistration registration = mock(InterceptorRegistration.class);
        when(registry.addInterceptor(any())).thenReturn(registration);
        when(registration.addPathPatterns(any(String[].class))).thenReturn(registration);

        // When
        webConfig.addInterceptors(registry);

        // Then
        verify(registry).addInterceptor(timezoneInterceptor);
        verify(registration).addPathPatterns("/**");
    }

    @Test
    void addArgumentResolvers_ShouldAddTimezoneArgumentResolver() {
        // Given
        @SuppressWarnings("unchecked")
        List<HandlerMethodArgumentResolver> resolvers = mock(List.class);

        // When
        webConfig.addArgumentResolvers(resolvers);

        // Then
        verify(resolvers).add(timezoneArgumentResolver);
    }
}
