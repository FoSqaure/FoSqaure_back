package com.project.FoSquare.service;

import com.project.FoSquare.domain.User;
import com.project.FoSquare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;
import java.util.List;

public class UserStatusService {
    @Autowired
    private UserRepository userRepository;

    // scheduled를 사용한 유저 상태 변경
    @Scheduled(cron = "0 0 0 * * ?") // 매일 자정에 실행
    public void userStatus() {
        List<User> suspendedUser = userRepository.findByAccountState("suspended");
        for (User user : suspendedUser) {
            if (user.getSignupDate().isBefore(LocalDateTime.now().minusMonths(6))) {
                user.setAccountState("deleted"); // suspended된 유저 중 6개월 이상 경과한 유저의 상태를 삭제 상태로 변경
                userRepository.save(user);
            }
        }
    }
}
