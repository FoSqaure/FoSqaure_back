package com.project.FoSquare.controller;

import com.project.FoSquare.domain.Post;
import com.project.FoSquare.domain.PostList;
import com.project.FoSquare.domain.User;
import com.project.FoSquare.dto.*;
import com.project.FoSquare.service.PostListService;
import com.project.FoSquare.service.PostService;
import jakarta.persistence.NoResultException;
import jakarta.persistence.NonUniqueResultException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
public class PostController {
    private PostService postService;
    private PostListService postListService;

    @Autowired
    public PostController(PostService postService, PostListService postListService) {
        this.postService = postService;
        this.postListService = postListService;
    }

    // 임시 로그인 End point
    @GetMapping("/login")
    public ResponseEntity<?> login (HttpServletRequest request) {
        HttpSession session = request.getSession();
        session.setAttribute("userUid", 1);
        session.setAttribute("auth", "user");
        return ResponseEntity.status(HttpStatus.OK).body("로그인 성공");
    }
    // 해당 게시판의 전체 게시글 조회 End point
    @GetMapping("/{enName}/posts")
    public ResponseEntity<?> getAllPosts (@PathVariable(name = "enName")String enName, @RequestParam(name = "pageNum") int pageNum, @RequestParam(name = "postNum") int postNum) {
        try{
            // 게시글 조회
            List<Post> posts = postService.findAllByPostName(enName, postNum, pageNum);
            // 조회한 List를 DTOList로 전환하기 위해 신규 List 생성
            List<ReadPostDTO> postDTOList = new ArrayList<>();
            // List를 순회하면서 DTO에 정보 전달
            for (Post post : posts){
                ReadPostDTO postDTO = new ReadPostDTO();
                postDTO.setUid(post.getUid());
                postDTO.setTitle(post.getTitle());
                postDTO.setContent(post.getContent());
                postDTO.setWriteDate(post.getWriteDate());
                postDTO.setModifyDate(post.getModifyDate());
                postDTO.setViewCount(post.getViewCount());
                postDTO.setCommentCount(post.getCommentCount());
                postDTO.setRecommendCount(post.getRecommendCount());
                postDTO.setSort(post.getSort());
                // 필요한 사용자 정보만 담기 위한 User 생성
                User user = new User();
                user.setNick(post.getUser().getNick());
                postDTO.setUser(user);
                postDTOList.add(postDTO);
            }
            // DTOList 반환
            return ResponseEntity.status(HttpStatus.OK).body(postDTOList);
            // 조회하려는 게시판이 없는 경우
        }catch(NoSuchFieldException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 없는 게시판입니다.");
            // 조회한 게시판이 삭제된 게시판인 경우
        }catch(IllegalStateException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 삭제된 게시판입니다.");
            // 예상하지 못한 오류가 발생한 경우
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace()[0]);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("서버 오류가 발생했습니다.");
        }
    }

    // 해당 게시판의 전체 게시글 개수 count End point
    @GetMapping("/{enName}/count")
    public ResponseEntity<?> countPosts (@PathVariable(name = "enName")String enName) {
        try{
            return ResponseEntity.status(HttpStatus.OK).body(postService.countPost(enName));
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("서버 오류가 발생했습니다.");
        }
    }

    // 메인 페이지 랜덤한 uid를 받아서 게시판 이름과 게시물을 반환하는 End point
    @PostMapping("/random/posts")
    public ResponseEntity<?> randomPost (@RequestParam(name = "pageNum") int pageNum, @RequestParam(name = "postNum") int postNum, @RequestBody RequestRandomPostDTO requestRandomPostDTO) {
        // 반환할 게시판 한글명 및 게시물 배열을 가진 DTO List 생성
        List<ResponseRandomPostDTO> responseRandomPostDTOList = new ArrayList<>();
        // uid 배열을 순회하며 DTO List 채울 로직 생성
        for (Integer integer : requestRandomPostDTO.getRandomNum()){
            // uid로 게시판 정보 조회
            PostList postList = postListService.readPostTable(integer);
            // 조회한 게시판 정보가 없을 시 return
            if(postList == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("없는 게시판을 조회할 수 없습니다.");
            }
            ResponseRandomPostDTO responseRandomPostDTO = new ResponseRandomPostDTO();
            // 있을 경우 반환할 게시판 정보에 한글명, 영문명 할당
            responseRandomPostDTO.setKrName(postList.getKrName());
            responseRandomPostDTO.setEnName(postList.getEnName());
            // 게시판의 게시물 List를 채우기 위해 생성
            List<ReadPostDTO> readPostDTOList = new ArrayList<>();
            try{
                // 조회한 게시판 정보의 영문명을 기준으로 게시물 조회
                List<Post> posts = postService.findAllByPostName(postList.getEnName(), postNum, pageNum);
                // 조회된 게시물 배열을 순회하면서 반환할 DTO 생성, 할당, List에 추가
                for (Post post : posts){
                    ReadPostDTO readPostDTO = new ReadPostDTO();
                    readPostDTO.setUid(post.getUid());
                    readPostDTO.setTitle(post.getTitle());
                    readPostDTO.setWriteDate(post.getWriteDate());
                    readPostDTO.setCommentCount(post.getCommentCount());
                    readPostDTOList.add(readPostDTO);
                }
                // 게시판의 게시물을 조회했을 때 게시판이 없는 경우
            }catch (NoSuchFieldException e){
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 없는 게시판입니다.");
                // 게시판의 게시물을 조회했을 때 게시판이 삭제된 경우
            }catch (IllegalStateException e){
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 삭제된 게시판입니다.");
                // 예상하지 못한 오류가 발생한 경우 로그 출력
            }catch (Exception e){
                log.error("Exception [Err_msg] : {}", e.getMessage());
                log.error("Exception [Err_Location] : {}", e.getStackTrace());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("서버에 오류가 발생했습니다.");
            }
            // 게시물 List를 DTO의 List 필드에 할당
            responseRandomPostDTO.setPosts(readPostDTOList);
            // DTO를 DTOList에 추가
            responseRandomPostDTOList.add(responseRandomPostDTO);
        }
        // DTOList를 응답에 포함시켜 반환
        return ResponseEntity.status(HttpStatus.OK).body(responseRandomPostDTOList);
    }

    // 신규 게시판 생성 End point
    @GetMapping("/make")
    public ResponseEntity<?> makePostTable (@RequestParam(name = "enName")String enName, HttpServletRequest request) {
        // 사용자의 session 검사
        HttpSession session = request.getSession(false);
        // 로그인하지 않은 경우
        if(session == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인을 해주세요.");
        }
        try{
            // 신규 게시판 생성
            postService.createPostTable(enName);
            return ResponseEntity.status(HttpStatus.OK).body("게시판이 정상적으로 생성되었습니다.");
            // 생성하려는 게시판이 삭제된 상태로 존재하는 경우
        }catch (IllegalStateException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 삭제된 게시판입니다.");
            // 생성하려는 게시판이 이미 존재하는 경우
        }catch (DuplicateKeyException e){
            return ResponseEntity.status(HttpStatus.CONFLICT).body("해당 게시판은 이미 존재하는 게시판입니다.");
            // 예상하지 못한 오류가 발생한 경우
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace()[0]);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("서버에 오류가 발생했습니다.");
        }
    }

    // 해당 게시판 신규 게시글 생성 End point
    @PostMapping("/{enName}/posts")
    public ResponseEntity<?> createPost (@PathVariable(name = "enName")String enName, @RequestBody CreatePostDTO createPostDTO, HttpServletRequest request) {
        // 사용자의 session 검사
        HttpSession session = request.getSession(false);
        // 로그인하지 않은 경우
        if(session == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인을 해주세요.");
        }
        // 제목을 입력하지 않은 경우
        if(createPostDTO.getTitle() == null || createPostDTO.getTitle().isBlank()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("제목을 입력해주세요.");
        }
        // 내용을 입력하지 않은 경우
        if(createPostDTO.getContent() == null || createPostDTO.getContent().isBlank()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("내용을 입력해주세요.");
        }
        // DTO를 Domain으로 전환
        Post post = new Post();
        post.setTitle(createPostDTO.getTitle());
        post.setContent(createPostDTO.getContent());
        if(createPostDTO.getSort() != null && !createPostDTO.getSort().isBlank()){
            post.setSort(createPostDTO.getSort());
        }
        User user = new User();
        user.setUid((int)session.getAttribute("userUid"));
        post.setUser(user);
        // 게시글 등록 진행
        try{
            postService.createPost(enName, post);
            return ResponseEntity.status(HttpStatus.OK).body("게시글이 정상적으로 등록되었습니다.");
            // 게시판이 없는 경우
        }catch (NoSuchFieldException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 없는 게시판입니다.");
            // 삭제된 게시판인 경우
        }catch (IllegalStateException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 삭제된 게시판입니다.");
            // 예상하지 못한 오류가 발생한 경우
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("서버에 오류가 발생했습니다.");
        }
    }

    // 해당 게시판의 게시글을 조회하는 End point
    @GetMapping("/{enName}/posts/{uid}")
    public ResponseEntity<?> readPost (@PathVariable(name = "enName")String enName, @PathVariable(name = "uid") int uid, HttpServletRequest request) {
        // 작성자 확인을 위한 session
        HttpSession session = request.getSession(false);
        try{
            // 게시글 조회
            Post foundPost = postService.readPost(enName, uid);
            // DTO 생성
            ReadPostDTO readPostDTO = new ReadPostDTO();
            // DTO에 정보 복사
            readPostDTO.setUid(foundPost.getUid());
            readPostDTO.setTitle(foundPost.getTitle());
            readPostDTO.setContent(foundPost.getContent());
            readPostDTO.setWriteDate(foundPost.getWriteDate());
            readPostDTO.setModifyDate(foundPost.getModifyDate());
            readPostDTO.setViewCount(foundPost.getViewCount()+1);
            readPostDTO.setCommentCount(foundPost.getCommentCount());
            readPostDTO.setRecommendCount(foundPost.getRecommendCount());
            readPostDTO.setSort(foundPost.getSort());
            // User 생성
            User user = new User();
            user.setNick(foundPost.getUser().getNick());
            readPostDTO.setUser(user);
            // 작성자인지 비교 후 isWriter 필드에 boolean으로 설정
            if(session != null){
                readPostDTO.setWriter(foundPost.getUser().getUid() == (int) session.getAttribute("userUid"));
            }
            postService.updateViewCount(foundPost.getViewCount()+1, enName, uid);
            return ResponseEntity.status(HttpStatus.OK).body(readPostDTO);
            // 게시판이 존재하지 않는 경우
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

    // 해당 게시판의 게시글을 수정하는 End point
    @PatchMapping("/{enName}/posts/{uid}")
    public ResponseEntity<?> updatePost (@PathVariable(name = "enName")String enName, @PathVariable(name = "uid")int uid, @RequestBody UpdatePostDTO updatePostDTO, HttpServletRequest request) {
        // 사용자의 session 확인
        HttpSession session = request.getSession(false);
        if(session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인을 해주세요.");
        }
        // 작성한 DTO 정보 확인 후 비어있는 경우 처리
        if(updatePostDTO.getTitle() == null || updatePostDTO.getTitle().isBlank()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("제목을 작성해주세요.");
        }
        if(updatePostDTO.getContent() == null || updatePostDTO.getContent().isBlank()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("내용을 작성해주세요.");
        }
        // 게시글 조회 후 사용자 비교 및 수정처리
        try{
            // 해당 게시판의 uid를 가진 게시글 조회
            Post foundPost = postService.readPost(enName, uid);
            // 로그인한 사용자와 게시글 작성자의 uid가 다른 경우 처리
            if(foundPost.getUser().getUid() != (int)session.getAttribute("userUid")){
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("해당 게시글을 수정할 권한이 없습니다.");
            }
            // DTO의 정보를 Domain으로 전달
            Post post = new Post();
            post.setUid(uid);
            post.setTitle(updatePostDTO.getTitle());
            post.setContent(updatePostDTO.getContent());
            post.setSort(updatePostDTO.getSort());
            postService.updatePost(enName, post);
            return ResponseEntity.status(HttpStatus.OK).body("게시글이 정상적으로 수정되었습니다.");
            // 게시판이 존재하지 않는 경우
        }catch (NoSuchFieldException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 없는 게시판입니다.");
            // 게시판이 삭제된 경우
        }catch (IllegalAccessException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 삭제된 게시판입니다.");
            // 게시글이 존재하지 않는 경우
        }catch (NoResultException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시글은 없는 게시글입니다.");
            // 게시글이 두 개 이상인 경우
        }catch (NonUniqueResultException e){
            return ResponseEntity.status(HttpStatus.CONFLICT).body("해당하는 게시글이 두 개 이상 있습니다.");
            // 게시글이 삭제된 경우
        }catch (IllegalStateException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시글은 삭제된 게시글입니다.");
            // 기존 게시글의 내용과 수정 내용이 동일한 경우
        }catch (DuplicateKeyException e){
            return ResponseEntity.status(HttpStatus.CONFLICT).body("기존 게시글과 동일합니다.");
            // 그 외의 예상하지 못한 오류가 발생한 경우
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("서버에 오류가 발생했습니다.");
        }
    }

    // 해당 게시판의 게시글을 삭제하는 End point
    @DeleteMapping("/{enName}/posts/{uid}")
    public ResponseEntity<?> deletePosts (@PathVariable(name = "enName")String enName, @PathVariable(name = "uid")int uid, HttpServletRequest request) {
        // 사용자가 로그인했는지 확인
        HttpSession session = request.getSession(false);
        if(session == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인을 해주세요.");
        }
        // 게시글 삭제 처리 진행
        try{
            // 게시글 조회 후 작성자의 uid와 사용자의 uid 비교
            Post foundPost = postService.readPost(enName, uid);
            // 작성자와 사용자가 다른 경우 처리
            if(foundPost.getUser().getUid() != (int)session.getAttribute("userUid")){
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("해당 게시글을 삭제할 권한이 없습니다.");
            }
            postService.deletePost(enName, uid);
            return ResponseEntity.status(HttpStatus.OK).body("게시글이 정상적으로 삭제되었습니다.");
            // 게시판이 없는 경우
        }catch (NoSuchFieldException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 없는 게시판입니다.");
            // 게시판이 삭제된 경우
        }catch (IllegalAccessException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 삭제된 게시판입니다.");
            // 게시글이 없는 경우
        }catch (NoResultException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시글은 없는 게시글입니다.");
            // 게시글이 두 개 이상인 경우
        }catch (NonUniqueResultException e){
            return ResponseEntity.status(HttpStatus.CONFLICT).body("해당 게시글이 두 개 이상 있습니다.");
            // 게시글이 삭제된 경우
        }catch (IllegalStateException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시글은 삭제된 게시글입니다.");
            // 예상하지 못한 오류가 발생한 경우
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("서버에 오류가 발생했습니다.");
        }
    }

    // 추천 수 업데이트 End point
    @PostMapping("/posts/rc")
    public ResponseEntity<?> updateRecommendCount (@RequestBody UpdateVCRCountDTO updateVCRCountDTO) {
        try{
            postService.updateRecommendCount(updateVCRCountDTO.getCount(), updateVCRCountDTO.getPostName(), updateVCRCountDTO.getPostNum());
            return ResponseEntity.status(HttpStatus.OK).body("수정 완료");
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_msg] : {}", e.getStackTrace());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("서버에 오류가 발생했습니다.");
        }
    }

    // 댓글 수 업데이트 End point
    @PostMapping("/posts/cc")
    public ResponseEntity<?> updateCommentCount (@RequestBody UpdateVCRCountDTO updateVCRCountDTO) {
        try{
            postService.updateCommentCount(updateVCRCountDTO.getCount(), updateVCRCountDTO.getPostName(), updateVCRCountDTO.getPostNum());
            return ResponseEntity.status(HttpStatus.OK).body("수정 완료");
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_msg] : {}", e.getStackTrace());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("서버에 오류가 발생했습니다.");
        }
    }
}