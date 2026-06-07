package com.myweb.backend;

import com.myweb.backend.service.user.LoginAttemptService;
import com.myweb.backend.utils.exception.RTException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LoginAttemptServiceTest {

    @Autowired
    private LoginAttemptService loginAttemptService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String TEST_KEY = "test_user";

    @BeforeEach
    void setUp() {
        redisTemplate.delete("login_attempt:" + TEST_KEY);
    }

    @Test
    void testLoginFailed_Increment() {
        loginAttemptService.loginFailed(TEST_KEY);
        loginAttemptService.loginFailed(TEST_KEY);
        Object value = redisTemplate.opsForValue().get("login_attempt:" + TEST_KEY);
        assertNotNull(value);
        assertEquals(2, Integer.parseInt(value.toString()));
    }

    @Test
    void testLoginSucceeded_Clear() {
        loginAttemptService.loginFailed(TEST_KEY);
        loginAttemptService.loginSucceeded(TEST_KEY);
        Object value = redisTemplate.opsForValue().get("login_attempt:" + TEST_KEY);
        assertNull(value);
    }

    @Test
    void testIsBlocked_NotBlocked() {
        assertFalse(loginAttemptService.isBlocked(TEST_KEY));
        loginAttemptService.loginFailed(TEST_KEY);
        loginAttemptService.loginFailed(TEST_KEY);
        assertFalse(loginAttemptService.isBlocked(TEST_KEY));
    }

    @Test
    void testIsBlocked_Blocked() {
        for (int i = 0; i < 5; i++) {
            loginAttemptService.loginFailed(TEST_KEY);
        }
        assertThrows(RTException.class, () -> {
            loginAttemptService.isBlocked(TEST_KEY);
        });
    }
}
