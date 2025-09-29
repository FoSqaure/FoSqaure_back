package com.project.FoSquare.repository;

import com.project.FoSquare.domain.Recommend;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RecommendRepository extends JpaRepository<Recommend, Integer> {
    Optional<Recommend> findByPostNameAndPostNumAndUserUid(String postName, int postNum, int userUid);
}
