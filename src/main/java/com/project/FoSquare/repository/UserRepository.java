package com.project.FoSquare.repository;

import com.project.FoSquare.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// User 엔티티와 연결된 JPA 리포지토리. 데이터베이스와 통신하여 User 데이터를 관리
public interface UserRepository extends JpaRepository<User, Integer> {

    // 사용자 ID로 User 객체를 찾기 위한 메서드
    User findById(String id);

    List<User> findByAccountState(String accountState);

    boolean existsById(String id);

    boolean existsByNick(String nick);

    Optional<User> findByEmail(String email);

    Optional<User> findByIdAndEmail(String id, String email);
}