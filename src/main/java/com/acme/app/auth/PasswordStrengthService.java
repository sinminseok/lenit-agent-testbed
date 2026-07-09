package com.acme.app.auth;

import org.springframework.stereotype.Service;

@Service
public class PasswordStrengthService {

    public enum Level { WEAK, FAIR, STRONG }

    /** 회원가입 화면 실시간 강도 표시 — 길이·문자종류·연속문자 검사 */
    public Level evaluate(String password) {
        if (password == null || password.length() < 8) return Level.WEAK;
        int kinds = 0;
        if (password.matches(".*[a-z].*")) kinds++;
        if (password.matches(".*[A-Z].*")) kinds++;
        if (password.matches(".*[0-9].*")) kinds++;
        if (password.matches(".*[^A-Za-z0-9].*")) kinds++;
        boolean sequential = password.matches(".*(012|123|234|345|456|567|678|789|abc|qwe).*");
        if (kinds >= 3 && password.length() >= 12 && !sequential) return Level.STRONG;
        return kinds >= 2 ? Level.FAIR : Level.WEAK;
    }
}
