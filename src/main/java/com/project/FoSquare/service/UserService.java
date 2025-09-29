package com.project.FoSquare.service;

import com.project.FoSquare.domain.User;
import com.project.FoSquare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository; // UserRepository 주입

    @Autowired
    private EmailVerificationService emailVerificationService; // 이메일 인증 서비스 주입

    // 회원가입 처리: 이메일 인증 여부 확인 후 가입
    public User signup(User user) {
        return userRepository.save(user);
    }

    // 아이디 중복 확인
    public boolean checkIdAvailable(String id) {
        return !userRepository.existsById(id); // 아이디 중복 확인
    }

    // 닉네임 중복 확인
    public boolean checkNickAvailable(String nick) {
        return !userRepository.existsByNick(nick); // 닉네임 중복 확인
    }

    // 로그인 처리: ID와 비밀번호 확인
    public User login(String id, String pw) {
        User user = userRepository.findById(id);
        if (user != null && user.getPw().equals(pw)) {
            return user; // ID와 비밀번호 일치하면 User 객체 반환
        }
        return null; // 일치하지 않으면 null 반환
    }

    // UID로 회원 정보 조회
    public User getUserInfo(Integer uid) {
        return userRepository.findById(uid).orElse(null); // UID로 회원 정보 조회
    }

    // 회원 정보 업데이트: 필드가 유효한 경우 업데이트
    public User updateUserInfo(Integer uid, User updateUser) {
        return userRepository.findById(uid).map(user -> {
            if (updateUser.getNick() != null && !updateUser.getNick().isEmpty()) {
                user.setNick(updateUser.getNick());
            }
            if (updateUser.getEmail() != null && !updateUser.getEmail().isEmpty()) {
                user.setEmail(updateUser.getEmail());
            }
            if (updateUser.getPw() != null && !updateUser.getPw().isEmpty()) {
                user.setPw(updateUser.getPw());
            }
            return userRepository.save(user); // 업데이트된 유저 저장
        }).orElseThrow(() -> new RuntimeException("회원정보를 찾을 수 없음"));
    }

    // 소프트 삭제 처리: 계정 상태를 'deleted'로 변경
    public User deleteUser(Integer uid) {
        return userRepository.findById(uid).map(user -> {
            user.setAccountState("deleted");
            return userRepository.save(user);
        }).orElseThrow(() -> new RuntimeException("유저를 찾을 수 없음"));
    }

    // 계정 상태 업데이트
    public User updateAccountStatus(Integer uid, String newState) {
        return userRepository.findById(uid).map(user -> {
            user.setAccountState(newState);
            return userRepository.save(user);
        }).orElseThrow(() -> new RuntimeException("유저를 찾을 수 없음"));
    }

    // 이메일로 아이디 찾기
    public String findByEmail(String email) {
        Optional<User> userOptional = userRepository.findByEmail(email);
        if (userOptional.isPresent()) {
            return userOptional.get().getId(); // 이메일로 ID 반환
        }
        return null; // 이메일이 없으면 null 반환
    }

    // 아이디와 이메일로 비밀번호 찾기
    public String findPassword(String id, String email) {
        Optional<User> user = userRepository.findByIdAndEmail(id, email);
        if (user.isPresent()) {
            User foundUser = user.get();
            return foundUser.getPw();  // 비밀번호 반환
        }
        return null;  // 사용자가 없으면 null 반환
    }

    // 아이디와 이메일 검증
    public boolean verifyIdAndEmail(String id, String email) {
        Optional<User> userOptional = userRepository.findByIdAndEmail(id, email);
        return userOptional.isPresent(); // 아이디와 이메일 검증
    }
}
