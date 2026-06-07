package com.myweb.backend.service.impl.user;

import com.myweb.backend.config.MailConfig;
import com.myweb.backend.service.user.EmailCodeService;
import com.myweb.backend.service.user.MailService;
import com.myweb.backend.utils.annotation.RateLimit;
import com.myweb.backend.utils.exception.ErrorCode;
import com.myweb.backend.utils.exception.RTException;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

@Service
public class EmailCodeServiceImpl implements EmailCodeService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private MailService mailService;

    @Autowired
    private MailConfig mailConfig;

    private static final String EMAIL_CODE_PREFIX = "email_code:";
    private static final String EMAIL_PATTERN = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";

    @Override
    public void sendCode(String email, String type) {
        checkRateLimit(email);
        if (!isValidEmail(email)) {
            throw new RTException(ErrorCode.EMAIL_FORMAT_ERROR.getCode(), ErrorCode.EMAIL_FORMAT_ERROR.getMsg());
        }

        String code = generateCode();
        String salt = generateSalt();
        String hashedCode = hashCode(code, salt);

        String key = buildKey(email, type);
        String value = hashedCode + ":" + salt;

        redisTemplate.opsForValue().set(key, value, mailConfig.getCodeExpireMinutes(), TimeUnit.MINUTES);

        mailService.sendCodeMail(email, code, type);
    }

    @Override
    public boolean verifyCode(String email, String code, String type, boolean deleteAfterVerify) {
        if (StringUtils.isEmpty(email) || StringUtils.isEmpty(code)) {
            throw new RTException(ErrorCode.PARAM_ERROR.getCode(), ErrorCode.PARAM_ERROR.getMsg());
        }

        String key = buildKey(email, type);
        Object value = redisTemplate.opsForValue().get(key);

        if (value == null) {
            throw new RTException(ErrorCode.EMAIL_CODE_EXPIRED.getCode(), ErrorCode.EMAIL_CODE_EXPIRED.getMsg());
        }

        String[] parts = value.toString().split(":");
        if (parts.length != 2) {
            if (deleteAfterVerify) {
                redisTemplate.delete(key);
            }
            throw new RTException(ErrorCode.EMAIL_CODE_ERROR.getCode(), ErrorCode.EMAIL_CODE_ERROR.getMsg());
        }

        String storedHash = parts[0];
        String salt = parts[1];
        String inputHash = hashCode(code, salt);

        boolean valid = storedHash.equals(inputHash);

        if (deleteAfterVerify) {
            redisTemplate.delete(key);
        }

        if (!valid) {
            throw new RTException(ErrorCode.EMAIL_CODE_ERROR.getCode(), ErrorCode.EMAIL_CODE_ERROR.getMsg());
        }

        return true;
    }

    private String generateCode() {
        return RandomStringUtils.randomNumeric(6);
    }

    private String generateSalt() {
        return RandomStringUtils.randomAlphanumeric(8);
    }

    private String hashCode(String code, String salt) {
        return DigestUtils.md5Hex(code + salt);
    }

    private String buildKey(String email, String type) {
        return EMAIL_CODE_PREFIX + type + ":" + email;
    }

    private boolean isValidEmail(String email) {
        if (StringUtils.isEmpty(email)) {
            return false;
        }
        return Pattern.matches(EMAIL_PATTERN, email);
    }

    private void checkRateLimit(String email) {
        String emailKey = "rate_limit:email_send:" + email;
        Long emailCount = redisTemplate.opsForValue().increment(emailKey, 1);
        if (emailCount != null && emailCount == 1) {
            redisTemplate.expire(emailKey, mailConfig.getEmailRateLimitSeconds(), TimeUnit.SECONDS);
        }
        if (emailCount != null && emailCount > 1) {
            throw new RTException(ErrorCode.RATE_LIMIT_EMAIL.getCode(), ErrorCode.RATE_LIMIT_EMAIL.getMsg());
        }

        String ipKey = "rate_limit:email_send_ip:" + getIpAddress();
        Long ipCount = redisTemplate.opsForValue().increment(ipKey, 1);
        if (ipCount != null && ipCount == 1) {
            redisTemplate.expire(ipKey, 3600, TimeUnit.SECONDS);
        }
        if (ipCount != null && ipCount > mailConfig.getIpRateLimitPerHour()) {
            throw new RTException(ErrorCode.RATE_LIMIT_IP.getCode(), ErrorCode.RATE_LIMIT_IP.getMsg());
        }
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
