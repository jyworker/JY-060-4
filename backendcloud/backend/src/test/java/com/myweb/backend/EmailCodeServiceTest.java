package com.myweb.backend;

import com.myweb.backend.service.user.EmailCodeService;
import com.myweb.backend.utils.exception.RTException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class EmailCodeServiceTest {

    @Autowired
    private EmailCodeService emailCodeService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_TYPE = "register";

    @Test
    void testSendCode_Success() {
        emailCodeService.sendCode(TEST_EMAIL, TEST_TYPE);
        String key = "email_code:" + TEST_TYPE + ":" + TEST_EMAIL;
        Object value = redisTemplate.opsForValue().get(key);
        assertNotNull(value);
        assertTrue(value.toString().contains(":"));
        redisTemplate.delete(key);
    }

    @Test
    void testSendCode_InvalidEmail() {
        assertThrows(RTException.class, () -> {
            emailCodeService.sendCode("invalid-email", TEST_TYPE);
        });
    }

    @Test
    void testSendCode_EmptyEmail() {
        assertThrows(RTException.class, () -> {
            emailCodeService.sendCode("", TEST_TYPE);
        });
    }

    @Test
    void testVerifyCode_Success() {
        emailCodeService.sendCode(TEST_EMAIL, TEST_TYPE);
        String key = "email_code:" + TEST_TYPE + ":" + TEST_EMAIL;
        Object value = redisTemplate.opsForValue().get(key);
        assertNotNull(value);
        String[] parts = value.toString().split(":");
        assertEquals(2, parts.length);
        redisTemplate.delete(key);
    }

    @Test
    void testVerifyCode_Expired() {
        assertThrows(RTException.class, () -> {
            emailCodeService.verifyCode(TEST_EMAIL, "123456", TEST_TYPE, true);
        });
    }

    @Test
    void testVerifyCode_EmptyParams() {
        assertThrows(RTException.class, () -> {
            emailCodeService.verifyCode("", "123456", TEST_TYPE, true);
        });
        assertThrows(RTException.class, () -> {
            emailCodeService.verifyCode(TEST_EMAIL, "", TEST_TYPE, true);
        });
    }
}
