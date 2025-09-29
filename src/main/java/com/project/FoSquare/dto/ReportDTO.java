package com.project.FoSquare.dto;

import com.project.FoSquare.domain.Comment;
import com.project.FoSquare.domain.PostList;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportDTO {
    private Integer uid;
    private String content;
    private String postName;
    private Integer postNum;
    private String user;
    private Comment comment;
    private PostList postList;
}
