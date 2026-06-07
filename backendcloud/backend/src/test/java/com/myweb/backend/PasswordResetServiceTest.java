package com.myweb.backend;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myweb.backend.mapper.UserMapper;
import com.myweb.backend.pojo.User;
import com.myweb.backend.service.user.EmailCodeService;
import com.myweb.backend.service.user.account.PasswordResetService;
import com.myweb.backend.utils.form.PasswordResetForm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PasswordResetServiceTest {

    @Autowired
    private PasswordResetService passwordResetService;

    @Autowired
    private EmailCodeService emailCodeService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String TEST_EMAIL = "reset_test@example.com";
    private static final String TEST_USERNAME = "reset_test_user";

    @BeforeEach
    void setUp() {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("email", TEST_EMAIL);
        userMapper.delete(wrapper);
        redisTemplate.delete("email_code:reset:" + TEST_EMAIL);
    }

    @Test
    void testResetPassword_Success() {
        User user = new User();
        user.setUsername(TEST_USERNAME);
        user.setEmail(TEST_EMAIL);
        user.setPassword(passwordEncoder.encode("oldPassword123"));
        user.setRating(1500);
        user.setPhoto("test.jpg");
        userMapper.insert(user);

        emailCodeService.sendCode(TEST_EMAIL, "reset");
        String codeKey = "email_code:reset:" + TEST_EMAIL;
        Object value = redisTemplate.opsForValue().get(codeKey);
        assertNotNull(value);
        String[] parts = value.toString().split(":");
        String storedHash = parts[0];
        String salt = parts[1];

        PasswordResetForm form = new PasswordResetForm();
        form.setEmail(TEST_EMAIL);
        form.setNewPassword("newPassword123");
        form.setConfirmedPassword("newPassword123");

        String correctCode = findCodeForHash(storedHash, salt);
        form.setCode(correctCode);

        Map<String, String> result = passwordResetService.resetPassword(form);
        assertEquals("success", result.get("success_message"));

        User updatedUser = userMapper.selectOne(new QueryWrapper<User>().eq("email", TEST_EMAIL));
        assertTrue(passwordEncoder.matches("newPassword123", updatedUser.getPassword()));
    }

    @Test
    void testResetPassword_EmailNotExists() {
        PasswordResetForm form = new PasswordResetForm();
        form.setEmail("nonexist@example.com");
        form.setCode("123456");
        form.setNewPassword("newPass123");
        form.setConfirmedPassword("newPass123");

        Map<String, String> result = passwordResetService.resetPassword(form);
        assertEquals("邮箱未注册", result.get("success_message"));
    }

    @Test
    void testResetPassword_PasswordNotMatch() {
        User user = new User();
        user.setUsername(TEST_USERNAME);
        user.setEmail(TEST_EMAIL);
        user.setPassword(passwordEncoder.encode("oldPassword123"));
        user.setRating(1500);
        user.setPhoto("test.jpg");
        userMapper.insert(user);

        emailCodeService.sendCode(TEST_EMAIL, "reset");
        String codeKey = "email_code:reset:" + TEST_EMAIL;
        Object value = redisTemplate.opsForValue().get(codeKey);
        assertNotNull(value);
        String[] parts = value.toString().split(":");
        String storedHash = parts[0];
        String salt = parts[1];

        PasswordResetForm form = new PasswordResetForm();
        form.setEmail(TEST_EMAIL);
        form.setNewPassword("newPass123");
        form.setConfirmedPassword("differentPass456");

        String correctCode = findCodeForHash(storedHash, salt);
        form.setCode(correctCode);

        Map<String, String> result = passwordResetService.resetPassword(form);
        assertEquals("两次密码输入不一致", result.get("success_message"));
    }

    private String findCodeForHash(String hash, String salt) {
        for (int i = 0; i < 1000000; i++) {
            String code = String.format("%06d", i);
            String md5 = org.apache.commons.codec.digest.DigestUtils.md5Hex(code + salt);
            if (md5.equals(hash)) {
                return code;
            }
        }
        return "000000";
    }
}
