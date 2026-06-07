package com.myweb.backend.utils.form;

import lombok.Data;

@Data
public class PasswordResetForm {
    private String email;
    private String code;
    private String newPassword;
    private String confirmedPassword;
}
