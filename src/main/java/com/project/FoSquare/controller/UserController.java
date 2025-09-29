package com.project.FoSquare.controller;

import com.project.FoSquare.domain.User;
import com.project.FoSquare.dto.SignupRequestDTO;
import com.project.FoSquare.dto.VerificationRequestDTO; // dto에서 임포트
import com.project.FoSquare.service.EmailVerificationService;
import com.project.FoSquare.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

@RestController
@CrossOrigin(origins = "http://localhost:3000") // CORS 설정
public class UserController {

    @Autowired
    private UserService userService; // UserService 주입

    @Autowired
    private EmailVerificationService emailVerificationService; // EmailVerificationService 주입

    // 이메일 인증 코드 요청 (이메일만 사용)
    @PostMapping("/send-verification")
    public ResponseEntity<String> sendVerificationCode(@RequestBody VerificationRequestDTO request) {
        String email = request.getEmail(); // request에서 이메일을 추출합니다.
        emailVerificationService.sendVerificationCode(email);
        return ResponseEntity.ok("이메일 인증 코드가 발송되었습니다.");
    }

    // 이메일 인증 처리
    @PostMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(@RequestBody VerificationRequestDTO request) {
        boolean isVerified = emailVerificationService.verifyCode(request.getEmail(), request.getCode());
        return isVerified
                ? ResponseEntity.ok("이메일 인증이 완료되었습니다.")
                : ResponseEntity.badRequest().body("잘못된 인증 코드입니다.");
    }

    // 회원가입 API 엔드포인트: 새로운 회원을 등록
    @PostMapping("/signup")
    public ResponseEntity<User> signup(@RequestBody SignupRequestDTO request) {
        User user = request.getUser();
        try {
            userService.signup(user);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            System.out.println("회원가입 중 오류 발생: " + e.getMessage());
            return ResponseEntity.status(400).body(null); // 인증 실패 시 400 에러
        }
    }

    // 아이디 중복 확인
    @GetMapping("/check-id")
    public ResponseEntity<Boolean> checkId(@RequestParam(name = "id") String id) {
        boolean available = userService.checkIdAvailable(id);
        return ResponseEntity.ok(available);
    }

    // 닉네임 중복 확인
    @GetMapping("/check-nick")
    public ResponseEntity<Boolean> checkNick(@RequestParam(name = "nick") String nick) {
        boolean available = userService.checkNickAvailable(nick);
        return ResponseEntity.ok(available);
    }

    // 로그인 API 엔드포인트: ID와 PW로 로그인 요청을 처리
    @PostMapping("/login")
    public ResponseEntity<User> login(@RequestBody User loginRequest, HttpServletRequest request) {
        User user = userService.login(loginRequest.getId(), loginRequest.getPw()); // 로그인 로직 실행
        if (user != null) {
            HttpSession session = request.getSession();
            session.setAttribute("userUid", user.getUid()); // 로그인 성공 시 세션에 사용자 정보 저장
            return ResponseEntity.status(HttpStatus.OK).body(user); // 로그인 성공 시 사용자 정보 반환
        }
        return ResponseEntity.status(401).body(null); // 로그인 실패 시 401 반환
    }

    // 로그아웃 API 엔드포인트: 세션을 무효화하여 로그아웃 처리
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(); // 세션 가져오기
        session.invalidate(); // 세션 무효화
        return ResponseEntity.ok().build(); // 성공적으로 로그아웃 처리
    }

    // 회원 정보 조회 API 엔드포인트: 로그인된 사용자의 정보를 세션에서 가져와 반환
    @GetMapping("/info")
    public ResponseEntity<User> getUserInfo(HttpServletRequest request) {
        HttpSession session = request.getSession(); // 세션 가져오기
        Integer userUid = (Integer) session.getAttribute("userUid"); // 세션에서 UID 가져옴
        if (userUid != null) {
            User user = userService.getUserInfo(userUid); // UID로 유저 정보 반환
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.status(401).body(null); // 로그인하지 않은 경우 401 반환
    }

    // 회원 정보 수정 API 엔드포인트: 세션에 저장된 유저의 정보를 업데이트
    @PutMapping("/update/{uid}")
    public ResponseEntity<User> updateUserInfo(@PathVariable Integer uid, @RequestBody User updatedUser, HttpServletRequest request) {
        HttpSession session = request.getSession(); // 세션 가져오기
        User user = (User) session.getAttribute("user"); // 세션에서 로그인된 사용자 정보 가져옴
        if (user != null) {
            User updated = userService.updateUserInfo(user.getUid(), updatedUser); // 유저 정보 수정
            session.setAttribute("user", updated); // 세션에 업데이트된 유저 정보 저장
            return ResponseEntity.ok(updated); // 업데이트된 유저 정보 반환
        }
        return ResponseEntity.status(401).body(null); // 로그인되지 않은 경우 401 반환
    }

    // 이메일로 아이디 찾기
    @GetMapping("/find-id")
    public ResponseEntity<String> findByEmail(@RequestParam String email) {
        String id = userService.findByEmail(email);
        if (id != null) {
            return ResponseEntity.ok(id);
        } else {
            return ResponseEntity.status(404).body("해당 이메일로 등록된 아이디가 없습니다."); // 404 반환
        }
    }

    // 아이디와 이메일로 비밀번호 찾기
    @GetMapping("/find-password")
    public ResponseEntity<String> findPassword(@RequestParam String id, @RequestParam String email) {
        String password = userService.findPassword(id, email);
        if (password != null) {
            return ResponseEntity.ok(password);
        } else {
            return ResponseEntity.status(404).body("해당 정보로 등록된 사용자가 없습니다.");
        }
    }
}
