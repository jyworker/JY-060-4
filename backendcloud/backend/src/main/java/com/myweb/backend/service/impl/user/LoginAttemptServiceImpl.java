package com.myweb.backend.service.impl.user;

import com.myweb.backend.config.MailConfig;
import com.myweb.backend.service.user.LoginAttemptService;
import com.myweb.backend.utils.exception.ErrorCode;
import com.myweb.backend.utils.exception.RTException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class LoginAttemptServiceImpl implements LoginAttemptService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private MailConfig mailConfig;

    private static final String LOGIN_ATTEMPT_PREFIX = "login_attempt:";

    @Override
    public void loginFailed(String key) {
        String cacheKey = LOGIN_ATTEMPT_PREFIX + key;
        Long attempts = redisTemplate.opsForValue().increment(cacheKey, 1);
        if (attempts != null && attempts == 1) {
            redisTemplate.expire(cacheKey, mailConfig.getLoginFailLockMinutes(), TimeUnit.MINUTES);
        }
    }

    @Override
    public void loginSucceeded(String key) {
        String cacheKey = LOGIN_ATTEMPT_PREFIX + key;
        redisTemplate.delete(cacheKey);
    }

    @Override
    public boolean isBlocked(String key) {
        String cacheKey = LOGIN_ATTEMPT_PREFIX + key;
        Object attempts = redisTemplate.opsForValue().get(cacheKey);
        if (attempts != null) {
            int count = Integer.parseInt(attempts.toString());
            if (count >= mailConfig.getLoginFailMaxCount()) {
                throw new RTException(ErrorCode.LOGIN_FAILED_TOO_MANY.getCode(), ErrorCode.LOGIN_FAILED_TOO_MANY.getMsg());
            }
        }
        return false;
    }
}
