package com.myweb.backend.service.impl.user.account;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.myweb.backend.mapper.UserMapper;
import com.myweb.backend.pojo.User;
import com.myweb.backend.service.user.EmailCodeService;
import com.myweb.backend.service.user.account.PasswordResetService;
import com.myweb.backend.utils.exception.ErrorCode;
import com.myweb.backend.utils.form.PasswordResetForm;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailCodeService emailCodeService;

    @Override
    public Map<String, String> resetPassword(PasswordResetForm form) {
        Map<String, String> map = new HashMap<>();
        try {
            String email = form.getEmail();
            String code = form.getCode();
            String newPassword = form.getNewPassword();
            String confirmedPassword = form.getConfirmedPassword();

            if (StringUtils.isEmpty(email)) {
                map.put("success_message", "邮箱不能为空");
                return map;
            }
            if (StringUtils.isEmpty(code)) {
                map.put("success_message", "验证码不能为空");
                return map;
            }
            if (newPassword == null || confirmedPassword == null || newPassword.length() == 0 || confirmedPassword.length() == 0) {
                map.put("success_message", "密码不能为空");
                return map;
            }
            if (newPassword.length() >= 100) {
                map.put("success_message", "密码长度不能超过100");
                return map;
            }
            if (!newPassword.equals(confirmedPassword)) {
                map.put("success_message", ErrorCode.PASSWORD_NOT_MATCH.getMsg());
                return map;
            }

            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("email", email);
            List<User> users = userMapper.selectList(queryWrapper);
            if (users.isEmpty()) {
                map.put("success_message", ErrorCode.EMAIL_NOT_EXISTS.getMsg());
                return map;
            }

            emailCodeService.verifyCode(email, code, "reset", true);

            User user = users.get(0);
            String encodePassword = passwordEncoder.encode(newPassword);
            user.setPassword(encodePassword);
            userMapper.updateById(user);

            map.put("success_message", "success");
        } catch (Exception e) {
            map.put("success_message", e.getMessage());
        }
        return map;
    }
}
