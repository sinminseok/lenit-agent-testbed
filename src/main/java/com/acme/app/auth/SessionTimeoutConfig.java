package com.acme.app.auth;

import org.springframework.context.annotation.Configuration;

/** 세션 만료 5분 전 경고 배너 설정 — 아직 main 개발 단계, 미배포 */
@Configuration
public class SessionTimeoutConfig {
    public static final int WARNING_BEFORE_EXPIRY_MINUTES = 5;
}
