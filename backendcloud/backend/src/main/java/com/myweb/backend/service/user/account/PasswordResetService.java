package com.myweb.backend.service.user.account;

import com.myweb.backend.utils.form.PasswordResetForm;

import java.util.Map;

public interface PasswordResetService {
    Map<String, String> resetPassword(PasswordResetForm form);
}
