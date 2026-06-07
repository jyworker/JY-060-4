package com.myweb.backend.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
public class MailConfig {

    @Value("${spring.mail.host}")
    private String host;

    @Value("${spring.mail.port}")
    private Integer port;

    @Value("${spring.mail.username}")
    private String username;

    @Value("${spring.mail.password}")
    private String password;

    @Value("${spring.mail.properties.mail.smtp.auth}")
    private Boolean auth;

    @Value("${spring.mail.properties.mail.smtp.starttls.enable}")
    private Boolean starttlsEnable;

    @Value("${mail.code.expire-minutes:5}")
    private Integer codeExpireMinutes;

    @Value("${mail.rate-limit.email-seconds:60}")
    private Integer emailRateLimitSeconds;

    @Value("${mail.rate-limit.ip-per-hour:10}")
    private Integer ipRateLimitPerHour;

    @Value("${mail.login-fail.max-count:5}")
    private Integer loginFailMaxCount;

    @Value("${mail.login-fail.lock-minutes:30}")
    private Integer loginFailLockMinutes;
}
