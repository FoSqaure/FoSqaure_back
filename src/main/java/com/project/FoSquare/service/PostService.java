package com.project.FoSquare.service;

import com.project.FoSquare.domain.Post;
import com.project.FoSquare.repository.PostListRepository;
import com.project.FoSquare.repository.PostRepository;
import jakarta.persistence.NoResultException;
import jakarta.persistence.NonUniqueResultException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class PostService {
    private PostRepository postRepository;
    private PostListRepository postListRepository;

    @Autowired
    public PostService(PostRepository postRepository, PostListRepository postListRepository) {
        this.postRepository = postRepository;
        this.postListRepository = postListRepository;
    }

    /** 게시판 이름으로 해당 게시판에 존재하는 전체 게시글 조회 메서드
     * @param postName 게시판의 이름(영문명)
     * @return 조회된 게시글을 배열의 형태로 반환
     * @throws NoSuchFieldException 해당 게시판이 존재하지 않는 경우 발생
     * @throws IllegalStateException 해당 게시판이 이미 삭제된 게시판일 경우 발생
     * @throws Exception 예상하지 못한 오류 발생
     * */
    public List<Post> findAllByPostName (String postName, int postNum, int pageNum) throws Exception {
        // 해당 게시판이 존재하는지 확인하고 없으면 NoSuchFieldException 발생
        if(postListRepository.findByEnName(postName).isEmpty()){
            throw new NoSuchFieldException();
        }
        // 해당 게시판이 삭제된 게시판이면 IllegalStateException 발생
        if(postListRepository.findByEnName(postName).get().getDeleteyn().equals("y")){
            throw new IllegalStateException();
        }
        // 게시글 조회
        try{
            return postRepository.findAllByPostName(postName, postNum, pageNum);
            // 예상하지 못한 오류 발생 시 throw
        } catch (Exception e){
            throw new Exception();
        }
    }

    /** 신규 게시판 생성 요청 시 새로운 table 생성 메서드
     * @param postName 생성할 게시판의 이름(영문명)
     * @throws IllegalStateException 해당 게시판이 존재하지만 삭제된 상태(deleteyn = "y")인 경우 발생
     * @throws DuplicateKeyException 해당 게시판이 이미 존재하고 삭제된 상태가 아닌 경우 발생
     * @throws Exception 예상하지 못한 오류 발생
     * */
    public void createPostTable (String postName) throws Exception {
        // 해당 게시판이 존재하는지 확인
        if(postListRepository.findByEnName(postName).isPresent()){
            // 존재하지만 삭제상태인 경우 IllegalStateException 발생
            if(postListRepository.findByEnName(postName).get().getDeleteyn().equals("y")){
                throw new IllegalStateException();
            }
            // 존재하고 삭제된 상태도 아닌 경우 DuplicateKeyException 발생
            throw new DuplicateKeyException(null);
        }
        try{
            postRepository.createPostTable(postName);
        }catch (Exception e){
            throw new Exception();
        }
    }

    /** 신규 게시글 생성 메서드
     * @param postName 게시판 이름(영문명)
     * @param post 생성하려는 게시글 정보
     * @throws NoSuchFieldException 해당 게시판이 존재하지 않는 경우 발생
     * @throws IllegalStateException 해당 게시판이 존재하지만 삭제된 상태(deleteyn = "y")인 경우 발생
     * @throws Exception 예상하지 못한 오류 발생
     */
    public void createPost (String postName, Post post) throws Exception{
        // 해당 게시판이 존재하는지 확인하고 없으면 NoSuchFieldException 발생
        if(postListRepository.findByEnName(postName).isEmpty()){
            throw new NoSuchFieldException();
        }
        // 해당 게시판이 삭제된 게시판이면 IllegalStateException 발생
        if(postListRepository.findByEnName(postName).get().getDeleteyn().equals("y")){
            throw new IllegalStateException();
        }
        // 게시글 생성
        try{
            postRepository.createPost(postName, post);
            // 예상하지 못한 오류 발생 시 throw Exception
        }catch (Exception e){
            throw new Exception();
        }
    }

    /** 게시판에 있는 하나의 게시글을 조회하는 메서드
     * @param postName 게시판의 이름(영문명)
     * @param uid 게시글의 uid
     * @return 조회한 게시글 반환
     * @throws NoSuchFieldException 해당 게시판이 존재하지 않는 경우 발생
     * @throws IllegalAccessException 해당 게시판이 존재하지만 삭제된 상태(delete = "y")인 경우 발생
     * @throws NoResultException 조회한 게시글이 없는 경우 발생
     * @throws NonUniqueResultException 조회한 게시글이 두 개 이상인 경우 발생
     * @throws IllegalStateException 조회한 게시글이 이미 삭제된 게시글인 경우 발생
     * @throws Exception 그 외의 예상하지 못한 오류 발생
     */
    public Post readPost (String postName, int uid) throws Exception {
        // 해당 게시판이 존재하는지 확인하고 없으면 NoSuchFieldException 발생
        if(postListRepository.findByEnName(postName).isEmpty()){
            throw new NoSuchFieldException();
        }
        // 해당 게시판이 삭제된 게시판이면 IllegalAccessException 발생
        if(postListRepository.findByEnName(postName).get().getDeleteyn().equals("y")){
            throw new IllegalAccessException();
        }
        try{
            Post foundPost = postRepository.readPost(postName, uid);
            // 이미 삭제된 게시글인 경우 IllegalStateException 발생시킴
            if(foundPost.getDeleteyn().equals("y")){
                throw new IllegalStateException();
            }
            // 아닌 경우 조회한 게시글 반환
            return foundPost;
            // 검색 결과가 없을 때 발생하는 오류 처리
        } catch (NoResultException e){
            throw new NoResultException();
            // 검색 결과가 두 개 이상일 때 발생하는 오류 처리
        } catch (NonUniqueResultException e){
            throw new NonUniqueResultException();
            // 이미 삭제된 게시글일 때 발생시킨 오류 처리
        } catch (IllegalStateException e){
            throw new IllegalStateException();
            // 그 외의 예상하지 못한 오류 처리
        } catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace());
            throw new Exception();
        }
    }

    public int countPost (String enName) throws Exception {
        try{
            return postRepository.countPost(enName);
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace());
            throw new Exception();
        }
    }

    /** 게시판에 있는 게시글을 수정하는 메서드
     * @param postName 게시판 이름(영문명)
     * @param post 게시글 수정 정보
     * @throws NoSuchFieldException 해당 게시판이 존재하지 않는 경우 발생
     * @throws IllegalAccessException 해당 게시판이 존재하지만 삭제된 상태(deleteyn = "y")인 경우 발생
     * @throws IllegalStateException 해당 게시글이 삭제된 게시글인 경우 발생
     * @throws DuplicateKeyException 기존 게시글과 수정 내용이 동일한 경우 발생
     * @throws NoResultException 해당 uid를 가진 게시글이 존재하지 않을 경우 발생
     * @throws NonUniqueResultException 해당 uid를 가진 게시글이 두 개 이상 존재할 경우 발생
     * @throws Exception 그 외의 예상하지 못한 오류 발생
     */
    public void updatePost (String postName, Post post) throws Exception{
        // 해당 게시판이 존재하는지 확인하고 없으면 NoSuchFieldException 발생
        if(postListRepository.findByEnName(postName).isEmpty()){
            throw new NoSuchFieldException();
        }
        // 해당 게시판이 삭제된 게시판이면 IllegalAccessException 발생
        if(postListRepository.findByEnName(postName).get().getDeleteyn().equals("y")){
            throw new IllegalAccessException();
        }
        // 해당 uid를 가진 게시글 정보 확인
        try {
            Post foundPost = postRepository.readPost(postName, post.getUid());
            // 해당 게시글이 삭제된 게시글인 경우 IllegalStateException 발생
            if (foundPost.getDeleteyn().equals("y")) {
                throw new IllegalStateException();
            }
            // 기존 게시글 정보와 수정하려는 게시글의 정보가 같다면 DuplicateKeyException 발생
            if (foundPost.getTitle().equals(post.getTitle()) &&
                    foundPost.getContent().equals(post.getContent()) &&
                    foundPost.getSort().equals(post.getSort())){
                throw new DuplicateKeyException(null);
            }
        }catch (IllegalStateException e) {
            throw new IllegalStateException();
        }catch (DuplicateKeyException e) {
            throw new DuplicateKeyException(null);
            // 게시판에 해당 uid를 가진 게시글이 존재하지 않는 경우 발생
        }catch (NoResultException e){
            throw new NoResultException();
            // 게시판에 해당 uid를 가진 게시글이 2개 이상인 경우 발생
        }catch (NonUniqueResultException e){
            throw new NonUniqueResultException();
            // 그 외의 예상하지 못한 오류 발생
        }catch(Exception e){
            throw new Exception();
        }
        // 게시글 수정 진행
        try {
            postRepository.updatePost(postName, post);
            // 예상하지 못한 오류 발생
        } catch (Exception e){
            throw new Exception();
        }
    }

    /** 게시판에 있는 게시글을 삭제하는 메서드
     * @param postName 게시판 이름(영문명)
     * @param uid 게시글 uid
     * @throws NoSuchFieldException 해당 게시판이 존재하지 않는 경우
     * @throws IllegalAccessException 해당 게시판이 삭제된 상태(deleteyn = "y")인 경우
     * @throws IllegalStateException 해당 게시글이 이미 삭제된 게시글인 경우
     * @throws NoResultException 해당 uid를 가진 게시글이 존재하지 않는 경우
     * @throws NonUniqueResultException 해당 uid를 가진 게시글이 두 개 이상인 경우
     * @throws Exception 그 외의 예상하지 못한 오류 발생
     */
    public void deletePost (String postName, int uid) throws Exception{
        // 해당 게시판이 존재하는지 확인하고 없으면 NoSuchFieldException 발생
        if(postListRepository.findByEnName(postName).isEmpty()){
            throw new NoSuchFieldException();
        }
        // 해당 게시판이 삭제된 게시판이면 IllegalAccessException 발생
        if(postListRepository.findByEnName(postName).get().getDeleteyn().equals("y")){
            throw new IllegalAccessException();
        }
        // 해당 uid를 가진 게시글 정보 확인
        try {
            Post foundPost = postRepository.readPost(postName, uid);
            // 해당 게시글이 이미 삭제된 게시글인 경우 IllegalStateException 발생시킴
            if (foundPost.getDeleteyn().equals("y")) {
                throw new IllegalStateException();
            }
        }catch (IllegalStateException e){
            throw new IllegalStateException();
            // 게시판에 해당 uid를 가진 게시글이 존재하지 않는 경우 발생
        }catch (NoResultException e){
            throw new NoResultException();
            // 게시판에 해당 uid를 가진 게시글이 2개 이상인 경우 발생
        }catch (NonUniqueResultException e){
            throw new NonUniqueResultException();
            // 그 외의 예상하지 못한 오류 발생
        }catch(Exception e){
            throw new Exception();
        }
        try {
            postRepository.deletePost(postName, uid);
            // 예상하지 못한 오류 발생
        } catch (Exception e) {
            throw new Exception();
        }
    }

    /** view_count 수정 메서드
     * @param count 조회 수
     * @param postName 게시판 이름(영문명)
     * @param postNum 게시글 uid
     * @throws Exception 예상하지 못한 오류
     */
    public void updateViewCount (int count, String postName, int postNum) throws Exception {
        try {
            postRepository.updateViewCount(count, postName, postNum);
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace());
            throw new Exception();
        }
    }

    /** comment_count 수정 메서드
     * @param count 댓글 수
     * @param postName 게시판 이름(영문명)
     * @param postNum 게시글 uid
     * @throws Exception 예상하지 못한 오류
     */
    public void updateCommentCount (int count, String postName, int postNum) throws Exception {
        try {
            postRepository.updateCommentCount(count, postName, postNum);
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace());
            throw new Exception();
        }
    }

    /** recommend_count 수정 메서드
     * @param count 추천 수
     * @param postName 게시판 이름(영문명)
     * @param postNum 게시글 uid
     * @throws Exception 예상하지 못한 오류
     */
    public void updateRecommendCount (int count, String postName, int postNum) throws Exception {
        try {
            postRepository.updateRecommendCount(count, postName, postNum);
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace());
            throw new Exception();
        }
    }
}