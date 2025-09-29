package com.project.FoSquare.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class EmailVerificationService {

    // 메모리에 이메일과 인증 정보를 저장하기 위한 Map (인증 코드와 유효 시간)
    private final Map<String, VerificationInfo> verificationMap = new HashMap<>();
    private static final int CODE_LENGTH = 6; // 인증 코드 길이

    @Autowired
    private EmailService emailService; // EmailService를 주입받아 사용

    // 인증 코드 발송
    public void sendVerificationCode(String email) {
        String verificationCode = generateVerificationCode(); // 6자리 인증 코드 생성
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(10); // 인증 코드 유효 시간 (10분)

        // 이메일과 인증 코드를 맵에 저장
        verificationMap.put(email, new VerificationInfo(verificationCode, expiryTime));

        // EmailService를 사용해 이메일로 인증 코드 발송
        emailService.sendVerificationEmail(email, verificationCode);
    }

    // 6자리 인증 코드 생성 메서드
    private String generateVerificationCode() {
        SecureRandom random = new SecureRandom();
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            int digit = random.nextInt(10); // 0부터 9까지의 숫자
            code.append(digit);
        }
        return code.toString();
    }

    // 인증 코드 검증
    public boolean verifyCode(String email, String code) {
        VerificationInfo verificationInfo = verificationMap.get(email);

        if (verificationInfo == null) {
            return false; // 인증 정보가 없는 경우
        }

        // 인증 코드가 일치하고, 유효 시간이 지나지 않은 경우 인증 성공
        if (verificationInfo.getCode().equals(code) && LocalDateTime.now().isBefore(verificationInfo.getExpiryTime())) {
            verificationMap.remove(email); // 인증 성공 시 정보 삭제 (1회용)
            return true;
        }

        return false; // 인증 실패
    }

    // 내부 클래스: 인증 코드와 만료 시간을 저장
    private static class VerificationInfo {
        private final String code;
        private final LocalDateTime expiryTime;

        public VerificationInfo(String code, LocalDateTime expiryTime) {
            this.code = code;
            this.expiryTime = expiryTime;
        }

        public String getCode() {
            return code;
        }

        public LocalDateTime getExpiryTime() {
            return expiryTime;
        }
    }
}
