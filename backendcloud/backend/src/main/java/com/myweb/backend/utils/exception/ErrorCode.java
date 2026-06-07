package com.myweb.backend.utils.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    SUCCESS(200, "success"),

    PARAM_ERROR(400, "参数错误"),

    EMAIL_FORMAT_ERROR(1001, "邮箱格式错误"),

    EMAIL_SEND_FAILED(1002, "邮件发送失败"),

    EMAIL_CODE_EXPIRED(1003, "验证码已过期"),

    EMAIL_CODE_ERROR(1004, "验证码错误"),

    EMAIL_ALREADY_EXISTS(1005, "邮箱已被注册"),

    EMAIL_NOT_EXISTS(1006, "邮箱未注册"),

    RATE_LIMIT_EMAIL(1007, "同一邮箱60秒内只能发送一次验证码"),

    RATE_LIMIT_IP(1008, "同一IP每小时最多发送10次验证码"),

    LOGIN_FAILED_TOO_MANY(1009, "登录失败次数过多，请稍后再试"),

    PASSWORD_NOT_MATCH(1010, "两次密码输入不一致"),

    PASSWORD_RESET_FAILED(1011, "密码重置失败"),

    SERVER_ERROR(500, "服务器异常");

    private final Integer code;
    private final String msg;
}
