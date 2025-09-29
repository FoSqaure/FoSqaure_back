package com.project.FoSquare.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer uid;

    private String id;

    private String pw;

    private String nick;

    private String email;

    private String auth = "user";

    @Column(name = "signup_date")
    private LocalDateTime signupDate;

    @Column(name = "account_state")
    private String accountState = "active";

    @Column(nullable = true)
    private String token;

    public User(Integer uid, String id, String pw, String nick, String email, String auth, LocalDateTime signupDate, String accountState) {
        this.uid = uid;
        this.id = id;
        this.pw = pw;
        this.nick = nick;
        this.email = email;
        this.auth = auth;
        this.signupDate = signupDate;
        this.accountState = accountState;
    }
}