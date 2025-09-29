package com.project.FoSquare.repository;

import com.project.FoSquare.domain.PostList;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PostListRepository extends JpaRepository<PostList, Integer> {
    /** 게시판 영문명으로 게시판 정보 검색하는 메서드
     * @param enName 게시판 영문명
     * @return 영문명이 일치하는 게시판에 대한 정보 반환
     */
    Optional<PostList> findByEnName(String enName);
}
