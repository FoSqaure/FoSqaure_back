package com.project.FoSquare.controller;

import com.project.FoSquare.domain.Post;
import com.project.FoSquare.domain.Recommend;
import com.project.FoSquare.domain.User;
import com.project.FoSquare.dto.ReadPostDTO;
import com.project.FoSquare.service.PostService;
import com.project.FoSquare.service.RecommendService;
import jakarta.persistence.NoResultException;
import jakarta.persistence.NonUniqueResultException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
public class RecommendController {
    public RecommendService recommendService;
    public PostService postService;

    @Autowired
    public RecommendController(RecommendService recommendService, PostService postService) {
        this.recommendService = recommendService;
        this.postService = postService;
    }

    /** 게시글 추천 엔드포인트 */
    @PostMapping("/{postName}/recommend")
    public ResponseEntity<?> saveRecommendPost(@PathVariable(name = "postName") String postName,
                                                @RequestParam(name = "postNum") int postNum,
                                                HttpServletRequest request){
        HttpSession session = request.getSession(false);
        try {
            if (session == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("권한 없음");
            }
            int userUid = (int)session.getAttribute("userUid");

            boolean alreadyRecommended = recommendService.recommendedService(postName, postNum, userUid);
            if (alreadyRecommended) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("이미 추천한 게시글입니다.");
            }

            Recommend recommend = new Recommend();
            recommend.setPostName(postName);
            recommend.setPostNum(postNum);

            User user = new User();
            user.setUid(userUid);
            recommend.setUser(user);

            Post foundPost = postService.readPost(postName, postNum);

            ReadPostDTO readPostDTO = new ReadPostDTO();
            readPostDTO.setRecommendCount(foundPost.getRecommendCount() + 1);

            recommendService.recommendPostService(recommend);
            postService.updateRecommendCount(foundPost.getRecommendCount() + 1, postName, postNum);
            return ResponseEntity.status(HttpStatus.OK).body(recommend);
        }catch (NoSuchFieldException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("   해당 게시판은 없는 게시판입니다.");
            // 게시판이 삭제된 경우
        }catch (IllegalAccessException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 삭제된 게시판입니다.");
            // 게시글이 없는 경우
        }catch (NoResultException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시글은 없는 게시글입니다.");
            // 게시글이 두 개 이상 조회된 경우
        }catch (NonUniqueResultException e){
            return ResponseEntity.status(HttpStatus.CONFLICT).body("해당하는 게시글이 두 개 이상 있습니다.");
            // 게시글이 삭제된 경우
        }catch (IllegalStateException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시글은 삭제된 게시글입니다.");
            // 예상하지 못한 오류가 발생한 경우
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace()[0]);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("서버에 오류가 발생했습니다.");
        }
    }

    /** 게시글 추천 취소 엔드포인트 */
    @DeleteMapping("/{postName}/{postNum}/recommend/{recommendUid}")
    public ResponseEntity<?> deleteRecommendPost(@PathVariable(name = "postName") String postName,
                                                 @PathVariable(name = "postNum") Integer postNum,
                                                 @PathVariable(name = "recommendUid") Integer recommendUid,
                                                 HttpServletRequest request){
        HttpSession session = request.getSession(false);
        if(session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("권한 없음");
        }
        Recommend recommend = recommendService.findRecommendService(recommendUid);
        try {
            recommend.setPostName(postName);
            recommend.setPostNum(postNum);

            User user = new User();
            user.setUid((int)session.getAttribute("userUid"));
            recommend.setUser(user);

        } catch (NoResultException e){
            log.error("Exception [Err_Msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace()[0]);
            recommend = null;
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("잘못된 접근");
        } finally {
            recommendService.deleteRecommendPostService(recommend);
        }
        return ResponseEntity.status(HttpStatus.OK).body(null);
    }
}
