package com.project.FoSquare.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.DynamicInsert;

@Getter
@Setter
@Entity
@DynamicInsert
@Table(name = "postlist")
public class PostList {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer uid;
    @Column(name = "en_name")
    private String enName;
    @Column(name = "kr_name")
    private String krName;
    private String sort;
    private String deleteyn;
    private String description;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_uid")
    private User user;
}
