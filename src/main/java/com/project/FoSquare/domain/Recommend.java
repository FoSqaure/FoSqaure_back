package com.project.FoSquare.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.DynamicInsert;

@Getter
@Setter
@DynamicInsert
@Entity
public class Recommend {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer uid;
    @Column(name = "post_name")
    private String postName;
    @Column(name = "post_num")
    private Integer postNum;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_uid")
    private User user;
}
