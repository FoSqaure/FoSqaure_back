package com.project.FoSquare.dto;

import com.project.FoSquare.domain.User;
import jakarta.persistence.JoinColumn;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CommentDTO {
    private Integer uid;
    private String content;
    private String postName;
    private Integer postNum;
    private String deleteyn;
    private User user;
    private LocalDateTime WriteDate;
    private boolean isWriter = false;
}
