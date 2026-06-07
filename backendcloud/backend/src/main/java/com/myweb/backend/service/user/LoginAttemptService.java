package com.myweb.backend.service.user;

public interface LoginAttemptService {
    void loginFailed(String key);

    void loginSucceeded(String key);

    boolean isBlocked(String key);
}
