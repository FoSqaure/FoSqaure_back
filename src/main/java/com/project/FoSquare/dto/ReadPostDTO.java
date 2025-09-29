package com.project.FoSquare.dto;

import com.project.FoSquare.domain.User;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ReadPostDTO {
    private Integer uid;
    private String title;
    private String content;
    private LocalDateTime writeDate;
    private LocalDateTime modifyDate;
    private Integer viewCount;
    private Integer commentCount;
    private Integer recommendCount;
    private String sort;
    private User user;
    private boolean isWriter = false;
}
