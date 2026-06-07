package com.myweb.backend.service.impl.user;

import com.myweb.backend.service.user.MailService;
import com.myweb.backend.utils.exception.ErrorCode;
import com.myweb.backend.utils.exception.RTException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.util.Date;

@Service
public class MailServiceImpl implements MailService {

    @Autowired
    private JavaMailSender javaMailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String from;

    @Value("${spring.mail.properties.mail.smtp.from}")
    private String fromName;

    @Override
    public void sendHtmlMail(String to, String subject, String content) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(from, fromName);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);
            helper.setSentDate(new Date());
            javaMailSender.send(message);
        } catch (Exception e) {
            throw new RTException(ErrorCode.EMAIL_SEND_FAILED.getCode(), ErrorCode.EMAIL_SEND_FAILED.getMsg());
        }
    }

    @Override
    public void sendCodeMail(String to, String code, String type) {
        Context context = new Context();
        context.setVariable("code", code);
        context.setVariable("type", type);
        String content = templateEngine.process("email/emailCode", context);
        String subject;
        if ("register".equals(type)) {
            subject = "注册验证码";
        } else if ("reset".equals(type)) {
            subject = "重置密码验证码";
        } else {
            subject = "验证码";
        }
        sendHtmlMail(to, subject, content);
    }
}
