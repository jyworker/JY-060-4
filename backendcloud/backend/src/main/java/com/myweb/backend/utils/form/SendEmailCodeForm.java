package com.myweb.backend.utils.form;

import lombok.Data;

@Data
public class SendEmailCodeForm {
    private String email;
    private String type;
}
