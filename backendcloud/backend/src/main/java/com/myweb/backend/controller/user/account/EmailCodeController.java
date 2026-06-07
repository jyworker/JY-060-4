package com.myweb.backend.controller.user.account;

import com.myweb.backend.service.user.EmailCodeService;
import com.myweb.backend.utils.form.SendEmailCodeForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class EmailCodeController {

    @Autowired
    private EmailCodeService emailCodeService;

    @PostMapping("/api/user/email/code")
    public Map<String, String> sendEmailCode(@RequestBody SendEmailCodeForm form) {
        Map<String, String> map = new HashMap<>();
        try {
            emailCodeService.sendCode(form.getEmail(), form.getType());
            map.put("success_message", "success");
        } catch (Exception e) {
            map.put("success_message", e.getMessage());
        }
        return map;
    }
}
