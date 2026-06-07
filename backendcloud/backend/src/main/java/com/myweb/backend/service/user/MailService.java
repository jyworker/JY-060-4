package com.myweb.backend.service.user;

public interface MailService {
    void sendHtmlMail(String to, String subject, String content);

    void sendCodeMail(String to, String code, String type);
}
