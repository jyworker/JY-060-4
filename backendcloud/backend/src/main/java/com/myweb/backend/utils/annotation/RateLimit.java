package com.myweb.backend.utils.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {
    String key() default "";

    int limit() default 10;

    int period() default 3600;

    LimitType limitType() default LimitType.IP;

    enum LimitType {
        IP,
        EMAIL,
        CUSTOM
    }
}
