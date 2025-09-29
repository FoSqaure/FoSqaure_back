package com.project.FoSquare.controller;

import com.project.FoSquare.domain.PostList;
import com.project.FoSquare.domain.User;
import com.project.FoSquare.dto.AddPostListDTO;
import com.project.FoSquare.dto.CountPostListDTO;
import com.project.FoSquare.dto.ModifyPostListDTO;
import com.project.FoSquare.dto.ReadPostListDTO;
import com.project.FoSquare.service.PostListService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
public class PostListController {
    private PostListService postListService;

    @Autowired
    public PostListController(PostListService postListService) {
        this.postListService = postListService;
    }

    // 전체 게시판 조회 End point
    @GetMapping("/postlist/all")
    public ResponseEntity<?> getPostListAll () {
        // List로 결과 반환
        List<PostList> postLists = postListService.readAllPostTable();
        // 요청에 대한 응답으로 사용할 DTOList 생성
        List<ReadPostListDTO> postListDTOList = new ArrayList<>();
        // List를 순환하면서 DTOList로 정보 전달
        for(PostList postList : postLists){
            ReadPostListDTO postListDTO = new ReadPostListDTO();
            postListDTO.setEnName(postList.getEnName());
            postListDTO.setKrName(postList.getKrName());
            postListDTO.setSort(postList.getSort());
            postListDTOList.add(postListDTO);
        }
        // 결과 반환
        return ResponseEntity.status(HttpStatus.OK).body(postListDTOList);
    }

    // 전체 게시판 개수 조회 End point
    @GetMapping("/postlist/count")
    public ResponseEntity<?> countPostList () {
        CountPostListDTO countPostListDTO = new CountPostListDTO();
        countPostListDTO.setCount(postListService.countPostList());
        return ResponseEntity.status(HttpStatus.OK).body(countPostListDTO);
    }

    // 신규 게시판 생성 시 게시판 목록에 정보 저장 요청 End point
    @PostMapping("/postlist")
    public ResponseEntity<?> addPostList (@RequestBody AddPostListDTO addPostListDTO, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if(session == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인을 해주세요.");
        }
        // 게시판 영문명을 작성하지 않거나 공백인 경우
        if(addPostListDTO.getEnName() == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("게시판 영문명을 작성해주세요.");
        }else if(addPostListDTO.getEnName().isBlank()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("게시판 영문명을 작성해주세요.");
        }
        // 게시판 한글명을 작성하지 않거나 공백인 경우
        if(addPostListDTO.getKrName() == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("게시판 한글명을 작성해주세요.");
        }else if(addPostListDTO.getKrName().isBlank()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("게시판 한글명을 작성해주세요.");
        }
        // 기존의 게시판 목록에 이미 존재하는 경우
        if(postListService.readPostTable(addPostListDTO.getEnName()) != null){
            return ResponseEntity.status(HttpStatus.CONFLICT).body("이미 존재하는 게시판입니다.");
        }
        PostList postList = new PostList();
        postList.setEnName(addPostListDTO.getEnName());
        postList.setKrName(addPostListDTO.getKrName());
        // 게시판 분류에 존재하는 공백 제거, 입력 안한 경우 default(기타)
        if(addPostListDTO.getSort() != null && !addPostListDTO.getSort().isBlank()){
            postList.setSort(addPostListDTO.getSort().replace(" ",""));
        }
        // 신청자의 uid를 담기 위한 인스턴스 생성
        User user = new User();
        user.setUid((int)session.getAttribute("userUid"));
        postList.setUser(user);
        // 게시판의 상세 설명이 존재하지 않을 경우 게시판 한글명과 동일하게 설정
        if(addPostListDTO.getDescription() == null || addPostListDTO.getDescription().isBlank()){
            postList.setDescription(addPostListDTO.getKrName());
        }else{
            postList.setDescription(addPostListDTO.getDescription());
        }
        // 게시판 정보 저장
        postListService.createPostTable(postList);
        return ResponseEntity.status(HttpStatus.OK).body("정상적으로 저장되었습니다.");
    }

    // 게시판 영문명을 받아서 나머지 정보를 반환하는 End point
    @GetMapping("/postlist")
    public ResponseEntity<?> getPostList (@RequestParam(name = "enName")String enName) {
        PostList postList = postListService.readPostTable(enName);
        // 영문명을 기준으로 조회한 게시판이 없는 경우 처리
        if(postList == null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 존재하지 않습니다.");
        }
        // 조회한 게시판이 삭제된 게시판인 경우 처리
        if(postList.getDeleteyn().equals("y")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 삭제된 게시판입니다.");
        }
        // 그 외의 경우 DTO에 정보를 옮겨담아서 반환
        ReadPostListDTO readPostListDTO = new ReadPostListDTO();
        readPostListDTO.setEnName(postList.getEnName());
        readPostListDTO.setKrName(postList.getKrName());
        readPostListDTO.setSort(postList.getSort());
        readPostListDTO.setDescription(postList.getDescription());
        return ResponseEntity.status(HttpStatus.OK).body(readPostListDTO);
    }

    // 게시판의 영문명을 받아서 게시판 정보를 수정하는 End point
    @PatchMapping("/postlist")
    public ResponseEntity<?> updatePostList (@RequestParam(name = "enName")String enName, @RequestBody ModifyPostListDTO modifyPostListDTO, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if(session == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인을 해주세요.");
        }
        PostList foundPostList = postListService.readPostTable(enName);
        if(foundPostList == null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 없는 게시판입니다.");
        }
        PostList postList = new PostList();
        postList.setUid(foundPostList.getUid());
        postList.setEnName(modifyPostListDTO.getEnName());
        postList.setKrName(modifyPostListDTO.getKrName());
        postList.setSort(modifyPostListDTO.getSort().replaceAll(" ",""));
        // 게시판 관리자 정보 업데이트 수정 필요
        User user = new User();
        user.setUid((int)session.getAttribute("userUid"));
        postList.setUser(user);
        try{
            postListService.updatePostTable(postList);
            return ResponseEntity.status(HttpStatus.OK).body("정상적으로 수정되었습니다.");
        } catch (NoSuchElementException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 없는 게시판입니다.");
        } catch (IllegalStateException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 삭제된 게시판입니다.");
        } catch (IllegalArgumentException e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("기존 정보와 동일합니다.");
        }
    }

    // 게시판 영문명을 받아서 게시판 정보를 삭제 상태로 수정하는 End point
    @DeleteMapping("/postlist")
    public ResponseEntity<?> deletePostList (@RequestParam(name = "enName")String enName, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if(session == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인을 해주세요.");
        }
        // 해당 게시판 정보 조회
        PostList foundPostList = postListService.readPostTable(enName);
        try{
            postListService.deletePostTable(foundPostList.getUid(), (int)session.getAttribute("userUid"));
            return ResponseEntity.status(HttpStatus.OK).body("정상적으로 삭제되었습니다.");
        } catch (NoSuchElementException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 없는 게시판입니다.");
        } catch (IllegalStateException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("해당 게시판은 이미 삭제된 게시판입니다.");
        } catch (AccessDeniedException e){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("해당 게시판을 삭제할 권한이 없습니다.");
        }
    }
}
