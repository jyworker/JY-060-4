package com.myweb.backend.utils.aspect;

import com.myweb.backend.utils.annotation.RateLimit;
import com.myweb.backend.utils.exception.ErrorCode;
import com.myweb.backend.utils.exception.RTException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

@Aspect
@Component
public class RateLimitAspect {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String RATE_LIMIT_PREFIX = "rate_limit:";

    @Around("@annotation(com.myweb.backend.utils.annotation.RateLimit)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RateLimit rateLimit = method.getAnnotation(RateLimit.class);

        String key = generateKey(rateLimit, joinPoint);
        int limit = rateLimit.limit();
        int period = rateLimit.period();

        Long count = redisTemplate.opsForValue().increment(key, 1);
        if (count != null && count == 1) {
            redisTemplate.expire(key, period, TimeUnit.SECONDS);
        }

        if (count != null && count > limit) {
            ErrorCode errorCode;
            if (rateLimit.limitType() == RateLimit.LimitType.EMAIL) {
                errorCode = ErrorCode.RATE_LIMIT_EMAIL;
            } else {
                errorCode = ErrorCode.RATE_LIMIT_IP;
            }
            throw new RTException(errorCode.getCode(), errorCode.getMsg());
        }

        return joinPoint.proceed();
    }

    private String generateKey(RateLimit rateLimit, ProceedingJoinPoint joinPoint) {
        StringBuilder sb = new StringBuilder(RATE_LIMIT_PREFIX);
        sb.append(rateLimit.key()).append(":");

        switch (rateLimit.limitType()) {
            case IP:
                sb.append(getIpAddress());
                break;
            case EMAIL:
                Object[] args = joinPoint.getArgs();
                if (args.length > 0 && args[0] instanceof String) {
                    sb.append(args[0]);
                } else {
                    sb.append(getIpAddress());
                }
                break;
            case CUSTOM:
            default:
                sb.append(getIpAddress());
                break;
        }
        return sb.toString();
    }

    private String getIpAddress() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return "unknown";
        }
        HttpServletRequest request = attributes.getRequest();
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
