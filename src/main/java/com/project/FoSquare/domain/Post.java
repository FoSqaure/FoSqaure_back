package com.project.FoSquare.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class Post {
    private int uid;
    private String title;
    private String content;
    private LocalDateTime writeDate;
    private LocalDateTime modifyDate;
    private int viewCount;
    private int commentCount;
    private int recommendCount;
    private String sort = "기타";
    private String deleteyn;
    private User user;

    public Post(int uid, String title, String content, LocalDateTime writeDate, LocalDateTime modifyDate, int viewCount, int commentCount,
                int recommendCount, String sort, String deleteyn, int userUid, String userId, String userPw, String userNick, String userEmail,
                String userAuth, LocalDateTime signupDate, String accountState) {
        this.uid = uid;
        this.title = title;
        this.content = content;
        this.writeDate = writeDate;
        this.modifyDate = modifyDate;
        this.viewCount = viewCount;
        this.commentCount = commentCount;
        this.recommendCount = recommendCount;
        this.sort = sort;
        this.deleteyn = deleteyn;
        this.user = new User(userUid, userId, userPw, userNick, userEmail, userAuth, signupDate, accountState);
    }

    @Override
    public String toString() {
        return "Post{" +
                "uid=" + uid +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", writeDate=" + writeDate +
                ", modifyDate=" + modifyDate +
                ", viewCount=" + viewCount +
                ", commentCount=" + commentCount +
                ", recommendCount=" + recommendCount +
                ", sort='" + sort + '\'' +
                ", deleteyn='" + deleteyn + '\'' +
                ", user=" + user +
                '}';
    }
}
