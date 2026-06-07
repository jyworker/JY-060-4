package com.myweb.backend.controller.user.account;

import com.myweb.backend.service.user.account.PasswordResetService;
import com.myweb.backend.utils.form.PasswordResetForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class PasswordResetController {

    @Autowired
    private PasswordResetService passwordResetService;

    @PostMapping("/api/user/account/password/reset")
    public Map<String, String> resetPassword(@RequestBody PasswordResetForm form) {
        return passwordResetService.resetPassword(form);
    }
}
