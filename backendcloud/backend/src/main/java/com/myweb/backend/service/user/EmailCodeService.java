package com.myweb.backend.service.user;

public interface EmailCodeService {
    void sendCode(String email, String type);

    boolean verifyCode(String email, String code, String type, boolean deleteAfterVerify);
}
