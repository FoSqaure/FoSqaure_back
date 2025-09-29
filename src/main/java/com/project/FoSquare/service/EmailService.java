package com.project.FoSquare.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendVerificationEmail(String to, String verificationCode) {
        // 이메일 유효성 검사
        if (!isValidEmail(to)) {
            throw new IllegalArgumentException("잘못된 이메일 주소: " + to);
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("3forest3@naver.com");
        message.setTo(to);
        message.setSubject("이메일 인증 코드");
        message.setText("인증 코드를 입력해서 이메일 인증을 완료 하세요:\n" + verificationCode);
        mailSender.send(message);
    }

    // 이메일 유효성 검사 메소드 추가
    private boolean isValidEmail(String email) {
        String emailRegex = "^[\\w-\\.]+@[\\w-]+\\.[a-zA-Z]{2,4}$"; // 간단한 이메일 정규 표현식
        return email.matches(emailRegex);
    }
}
