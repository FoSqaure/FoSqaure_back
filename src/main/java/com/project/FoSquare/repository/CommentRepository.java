package com.project.FoSquare.repository;

import com.project.FoSquare.domain.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Integer> {

    List<Comment> findByPostNameAndPostNum(String postName, int postNum);
}
