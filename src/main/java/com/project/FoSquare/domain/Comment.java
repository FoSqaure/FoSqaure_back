package com.project.FoSquare.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.DynamicInsert;

import java.time.LocalDateTime;

@Getter
@Setter
@DynamicInsert
@Entity
public class Comment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer uid;
    private String content;
    @Column(name = "post_name")
    private String postName;
    @Column(name = "post_num")
    private Integer postNum;
    private String deleteyn;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_uid")
    private User user;
    @Column(name = "write_date")
    private LocalDateTime writeDate;

    @Override
    public String toString() {
        return "Comment{" +
                "uid=" + uid +
                ", content='" + content + '\'' +
                ", postName='" + postName + '\'' +
                ", postNum=" + postNum +
                ", deleteyn='" + deleteyn + '\'' +
                ", user=" + user +
                ", writeDate=" + writeDate +
                '}';
    }
}
