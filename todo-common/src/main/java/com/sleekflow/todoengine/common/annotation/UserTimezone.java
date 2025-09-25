package com.sleekflow.todoengine.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to inject user timezone into controller method parameters
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface UserTimezone {
    
    /**
     * Whether the timezone parameter is required
     * @return true if required, false otherwise
     */
    boolean required() default false;
    
    /**
     * Default timezone if not provided
     * @return Default timezone string
     */
    String defaultValue() default "UTC";
}
