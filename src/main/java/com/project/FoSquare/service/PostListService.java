package com.project.FoSquare.service;

import com.project.FoSquare.domain.PostList;
import com.project.FoSquare.repository.PostListRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class PostListService {
    private PostListRepository postListRepository;

    @Autowired
    public PostListService(PostListRepository postListRepository) {
        this.postListRepository = postListRepository;
    }

    /** 신규 게시판 생성 요청 시 게시판 목록 Table에 추가하는 메서드
     * @param postList 신규 게시판의 영문명, 한글명, 분류(String)으로 구성된 Entity
     */
    public void createPostTable (PostList postList) {
        postListRepository.save(postList);
    }

    /** 모든 게시판 리스트를 반환하는 메서드
     * @return 사이트(DB)에 등록되있는 모든 게시판의 영문명, 한글명, 분류 반환
     */
    public List<PostList> readAllPostTable () {
        int count = (int) postListRepository.count();
        Sort sort = Sort.by(Sort.Direction.ASC, "krName");
        Pageable pageable = PageRequest.of(0, count, sort);
        return postListRepository.findAll(pageable).getContent();
    }

    /** 게시판 table의 수를 반환하는 메서드
     * @return postlist에 존재하는 요소의 개수 반환(int)
     */
    public int countPostList () {
        return (int) postListRepository.count();
    }

    /** 게시판 영문명으로 게시판에 대한 정보(한글명, 분류)를 조회하는 메서드
     * @param enName 게시판의 이름(영문명)
     * @return 조회된 게시판에 대한 정보 반환, 없으면 null 반환
     */
    public PostList readPostTable (String enName) {
        Optional<PostList> result = postListRepository.findByEnName(enName);
        return result.orElse(null);
    }

    /** 게시판 uid로 게시판에 대한 정보(영문명, 한글명, 분류)를 조회하는 메서드
     * @param uid 게시판의 uid
     * @return 조회된 게시판에 대한 정보 반환, 없으면 null 반환
     */
    public PostList readPostTable (int uid) {
        Optional<PostList> result = postListRepository.findById(uid);
        return result.orElse(null);
    }

    /** 게시판 목차 Table에 게시판의 영문명, 한글명, 분류를 수정하는 메서드
     * @param postList 게시판의 수정 후 정보
     * @throws NoSuchElementException 해당 게시판이 없는 경우 발생
     * @throws IllegalStateException 해당 게시판이 삭제된 게시판인 경우 발생
     * @throws IllegalArgumentException 요청 내용과 기존 내용이 동일할 경우 발생
     */
    public void updatePostTable (PostList postList) {
        // 게시판 목차 Table에서 게시판의 uid를 기준으로 검색, 없을 경우 NoSuchElementException 발생
        PostList foundPostList = postListRepository.findById(postList.getUid()).orElseThrow();
        // 검색 결과가 존재하지만 삭제된 경우 IllegalStateException 발생
        if(foundPostList.getDeleteyn().equals("y")){
            throw new IllegalStateException();
        }
        // 게시판 정보 수정을 요청한 Request가 기존 게시판 정보와 동일할 경우 IllegalArgumentException 발생
        if(foundPostList.getEnName().equals(postList.getEnName())
                && foundPostList.getKrName().equals(postList.getKrName())
                && foundPostList.getSort().equals(postList.getSort())){
            throw new IllegalArgumentException();
        }
        // 게시판 정보 수정 후 저장
        foundPostList.setEnName(postList.getEnName());
        foundPostList.setKrName(postList.getKrName());
        foundPostList.setSort(postList.getSort());
        foundPostList.setUser(postList.getUser());
        postListRepository.save(foundPostList);
    }

    /** 해당 게시판이 게시판 목차에서 가지고 있는 uid와 사용자 Session의 uid를 받아서 게시판을 삭제처리하는 메서드
     * @param uid 게시판이 게시판 목차에서 가지고 있는 uid
     * @param userUid 접속한 사용자의 uid
     * @throws NoSuchElementException 삭제 요청한 게시판이 없는 게시판인 경우 발생
     * @throws IllegalStateException 삭제 요청한 게시판이 이미 삭제된 게시판인 경우 발생
     * @throws AccessDeniedException 삭제 요청한 사용자가 권한이 없는 경우 발생
     */
    public void deletePostTable(int uid, int userUid) throws IllegalStateException, AccessDeniedException {
        // 게시판 목차 Table에서 게시판의 uid를 기준으로 검색, 없을 경우 NoSuchElementException 발생
        PostList foundPostList = postListRepository.findById(uid).orElseThrow();
        // 검색 결과가 존재하지만 삭제된 경우 IllegalStateException 발생
        if(foundPostList.getDeleteyn().equals("y")){
            throw new IllegalStateException();
        }
        // 관리자가 없을 경우 AccessDeniedException 발생
        if(foundPostList.getUser() == null){
            throw new AccessDeniedException(null);
        }
        // 관리자가 있지만 관리자가 아닌 경우 AccessDeniedException 발생
        if(foundPostList.getUser().getUid() != userUid){
            throw new AccessDeniedException(null);
        }
        // 삭제 진행
        foundPostList.setDeleteyn("y");
        postListRepository.save(foundPostList);
    }
}