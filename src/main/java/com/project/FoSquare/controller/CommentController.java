package com.project.FoSquare.controller;

import com.project.FoSquare.domain.Comment;
import com.project.FoSquare.domain.Post;
import com.project.FoSquare.domain.User;
import com.project.FoSquare.dto.CommentDTO;
import com.project.FoSquare.dto.ModifyCommentDTO;
import com.project.FoSquare.dto.ReadPostDTO;
import com.project.FoSquare.dto.SaveCommentDTO;
import com.project.FoSquare.service.CommentService;
import com.project.FoSquare.service.PostService;
import jakarta.persistence.NoResultException;
import jakarta.persistence.NonUniqueResultException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@RestController
public class CommentController {
    public CommentService commentService;
    public PostService postService;

    @Autowired
    public CommentController(CommentService commentService, PostService postService) {
        this.commentService = commentService;
        this.postService = postService;
    }

    /** 게시판 이름, 게시글 번호 참조하여 댓글 생성 */
    @PostMapping("/{postName}/comment")
    public ResponseEntity<?> saveComment(@RequestBody SaveCommentDTO saveCommentDTO,
                                         @PathVariable(name = "postName") String postName,
                                         @RequestParam(name = "uid") int postNum,
                                         HttpServletRequest request){
        HttpSession session = request.getSession(false);
        try {
        if(session == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("권한이 없습니다.");
        }
        if(saveCommentDTO.getContent() == null || saveCommentDTO.getContent().isBlank()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("잘못 된 요청");
        }
        Comment comment = new Comment();
        comment.setContent(saveCommentDTO.getContent());
        comment.setPostName(postName);
        comment.setPostNum(postNum);

        User user = new User();
        user.setUid((int)session.getAttribute("userUid"));
        comment.setUser(user);

        Post foundPost = postService.readPost(postName, postNum);
            System.out.println(foundPost);

        ReadPostDTO readPostDTO = new ReadPostDTO();
        readPostDTO.setCommentCount(foundPost.getCommentCount() + 1);

        commentService.saveCommentService(comment);
        postService.updateCommentCount(foundPost.getCommentCount() + 1, postName, postNum);

        return ResponseEntity.status(HttpStatus.OK).body(comment);
        }catch (NoSuchFieldException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 없는 게시판입니다.");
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

    /** 댓글 번호(uid)로 댓글 조회 */
    @GetMapping("/comment/{uid}")
    public ResponseEntity<?> findComment(@PathVariable(name = "uid")int uid){
        Comment comment = commentService.findCommentService(uid);
        System.out.println(comment);

        CommentDTO commentDTO = new CommentDTO();
        commentDTO.setContent(comment.getContent());

        User user = new User();
        user.setNick(comment.getUser().getNick());
        commentDTO.setUser(user);

        return ResponseEntity.status(HttpStatus.OK).body(commentDTO);
    }

    // 해당 게시글의 전체 댓글 조회 End point
    @GetMapping("/{postName}/comments")
    public ResponseEntity<?> getAllComments (@PathVariable(name = "postName") String postName, @RequestParam(name = "postNum") int postNum, HttpServletRequest request){
        HttpSession session = request.getSession(false);

        List<Comment> comments = commentService.foundAllCommentService(postName, postNum);

        List<CommentDTO> commentDTOList = new ArrayList<>();

        for (Comment comment : comments){
            CommentDTO commentDTO = new CommentDTO();
            commentDTO.setUid(comment.getUid());
            commentDTO.setPostName(comment.getPostName());
            commentDTO.setPostNum(comment.getPostNum());
            commentDTO.setContent(comment.getContent());
            commentDTO.setWriteDate(comment.getWriteDate());
            commentDTO.setDeleteyn(comment.getDeleteyn());
            if(session != null) {
                commentDTO.setWriter(comment.getUser().getUid() == (int)session.getAttribute("userUid"));
            }
            System.out.println(commentDTO.isWriter());

            User user = new User();
            user.setNick(comment.getUser().getNick());
            commentDTO.setUser(user);
            commentDTOList.add(commentDTO);
        }

        return ResponseEntity.status(HttpStatus.OK).body(commentDTOList);
    }

    @PatchMapping("/{postName}/comment")
    public ResponseEntity<?> modifyComment(@RequestBody ModifyCommentDTO saveCommentDTO, @PathVariable(name = "postName") String postName,
                                           @RequestParam(name = "postNum") int postNum, @RequestParam(name = "commentUid") int commentUid,
                                           HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        try {
        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("권한이 없습니다.");
        }
        if (saveCommentDTO.getContent() == null || saveCommentDTO.getContent().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("잘못 된 요청");
        }

        Comment foundComment = commentService.findCommentService(commentUid);

        if(foundComment.getUser().getUid() != (int)session.getAttribute("userUid")){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("해당 댓글을 삭제할 권한이 없습니다.");
        }

        Post foundPost = postService.readPost(postName, postNum);
        System.out.println(foundPost);

        foundComment.setContent(saveCommentDTO.getContent() + "수정됨");

        commentService.saveCommentService(foundComment);

        return ResponseEntity.status(HttpStatus.OK).body(null);
    }catch (NoSuchFieldException e){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 없는 게시판입니다.");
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

    @DeleteMapping("/{postName}/comment")
    public ResponseEntity<?> deleteComment(@PathVariable(name = "postName") String postName,
                                           @RequestParam(name = "postNum") int postNum,
                                           @RequestParam(name = "commentUid") int commentUid,
                                           HttpServletRequest request){
        HttpSession session = request.getSession(false);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("권한이 없습니다.");
        }
        try {

            Comment foundComment = commentService.findCommentService(commentUid);

            if(foundComment.getUser().getUid() != (int)session.getAttribute("userUid")){
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("해당 댓글을 삭제할 권한이 없습니다.");
            }

            foundComment.setDeleteyn("y");

            Post foundPost = postService.readPost(postName, postNum);
            System.out.println(foundPost);

            ReadPostDTO readPostDTO = new ReadPostDTO();
            readPostDTO.setCommentCount(foundPost.getCommentCount() - 1);

            postService.updateCommentCount(foundPost.getCommentCount() - 1, postName, postNum);
            commentService.saveCommentService(foundComment);
            return ResponseEntity.status(HttpStatus.OK).body(null);
        }catch (NoSuchFieldException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 없는 게시판입니다.");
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
}
