package com.project.FoSquare.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.DynamicInsert;

@Getter
@Setter
@Entity
@DynamicInsert
public class Report {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer uid;
    private String content;
    @Column(name = "post_name")
    private String postName;
    @Column(name = "post_num")
    private Integer postNum;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_uid")
    private User user;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comment_uid")
    private Comment comment;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "postlist_uid")
    private PostList postList;
}
