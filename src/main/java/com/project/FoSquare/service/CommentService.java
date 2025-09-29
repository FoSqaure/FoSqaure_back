package com.project.FoSquare.service;

import com.project.FoSquare.domain.Comment;
import com.project.FoSquare.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CommentService {
    CommentRepository commentRepository;

    @Autowired
    public CommentService(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    public Comment findCommentService(int uid){
        Optional<Comment> foundComment = commentRepository.findById(uid);
        if(foundComment.isPresent()){
            Comment comment = foundComment.get();
            return comment;
        }
        return null;
    }

    public List<Comment> foundAllCommentService(String postName, int postNum){
        List<Comment> foundComments = commentRepository.findByPostNameAndPostNum(postName, postNum);
        return foundComments;
    }

    public void saveCommentService(Comment comment){
        commentRepository.save(comment);
    }
}
