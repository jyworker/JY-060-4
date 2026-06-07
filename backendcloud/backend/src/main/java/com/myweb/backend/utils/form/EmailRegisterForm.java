package com.myweb.backend.utils.form;

import lombok.Data;

@Data
public class EmailRegisterForm {
    private String email;
    private String code;
    private String username;
    private String password;
    private String confirmedPassword;
}
