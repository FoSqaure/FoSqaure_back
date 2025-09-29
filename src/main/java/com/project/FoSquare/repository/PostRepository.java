package com.project.FoSquare.repository;

import com.project.FoSquare.domain.Post;
import com.project.FoSquare.domain.User;
import jakarta.persistence.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Repository
public class PostRepository {
    @PersistenceUnit
    private EntityManagerFactory entityManagerFactory;

    public PostRepository(EntityManagerFactory entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
    }

    /** 게시판 이름으로 해당 게시판에 존재하는 전체 게시글 조회 메서드
     * @param postName 조회하려는 게시판의 이름
     * @param pageNum 페이징 넘버
     * @param postNum 한 페이지에 표시할 게시글 수
     * @return 조회된 게시글을 배열의 형태로 반환
     * @throws Exception 예상하지 못한 오류 발생
     */
    public List<Post> findAllByPostName (String postName, int postNum, int pageNum) throws Exception {
        // Transaction 시작
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        transaction.begin();
        // 실행 시 오류가 발생할 경우 처리하기 위한 구문
        try {
            // createNativeQuery에 사용하기 위한 SQL문 생성
            String query = "SELECT " + postName + ".uid," +
                    " title," +
                    " content," +
                    " write_date AS writeDate," +
                    " modify_date AS modifyDate," +
                    " view_count AS viewCount," +
                    " comment_count AS commentCount," +
                    " recommend_count AS recommendCount," +
                    " sort," +
                    " deleteyn," +
                    " user.uid," +
                    " user.id," +
                    " user.pw," +
                    " user.nick," +
                    " user.email," +
                    " user.auth," +
                    " user.signup_date AS signupDate," +
                    " user.account_state AS accountState" +
                    " FROM " + postName +
                    " JOIN user ON " + postName + ".user_uid = user.uid " +
                    "WHERE deleteyn = 'n' ORDER BY " + postName + ".uid DESC " +
                    "LIMIT " + postNum + " OFFSET " + pageNum*postNum + ";";
            // SQL문을 args로 전달해 List로 결과값 반환
            List<Object[]> resultList = entityManager.createNativeQuery(query).getResultList();
            List<Post> posts = new ArrayList<>();
            for (Object[] result : resultList){
                // 각 Object[] 배열을 Post 객체로 변환
                Post post = new Post();
                post.setUid((Integer) result[0]);
                post.setTitle((String) result[1]);
                post.setContent((String) result[2]);
                post.setWriteDate(((Timestamp) result[3]).toLocalDateTime()); // Timestamp를 LocalDateTime으로 변환
                post.setModifyDate(((Timestamp) result[4]).toLocalDateTime());
                post.setViewCount((Integer) result[5]);
                post.setCommentCount((Integer) result[6]);
                post.setRecommendCount((Integer) result[7]);
                post.setSort((String) result[8]);
                post.setDeleteyn((String) result[9]);

                // User 객체 생성
                User user = new User();
                user.setUid((Integer) result[10]);
                user.setId((String) result[11]);
                user.setPw((String) result[12]);
                user.setNick((String) result[13]);
                user.setEmail((String) result[14]);
                user.setAuth((String) result[15]);
                user.setSignupDate(((Timestamp) result[16]).toLocalDateTime());
                user.setAccountState((String) result[17]);

                post.setUser(user);

                // Post 리스트에 추가
                posts.add(post);
            }
            transaction.commit();
            return posts;
        // 예상치 못한 오류가 발생했을 경우
        }catch (Exception e) {
            // 예외 log Message와 위치 출력
            log.error("Exception [Err_Msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace()[0]);
            // Transaction 되돌리기
            transaction.rollback();
            throw new Exception();
        }finally {
            entityManager.close();
        }
    }
    
    public int countPost(String enName) throws Exception {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        transaction.begin();
        try{
            String query = "SELECT COUNT(*) FROM " + enName + " WHERE deleteyn = 'n';";
            Object result = entityManager.createNativeQuery(query).getSingleResult();
            int count = ((Number) result).intValue();
            transaction.commit();
            entityManager.close();
            return count;
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace());
            transaction.rollback();
            entityManager.close();
            throw new Exception();
        }
    }

    /** 게시판에 게시글을 저장하는 메서드
     * @param postName 저장하려는 게시판의 이름(영문명)
     * @param post 저장하려는 게시글의 정보
     * @throws Exception 예상하지 못한 오류 발생
     */
    public void createPost (String postName, Post post) throws Exception {
        // Transaction 생성
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        transaction.begin();
        // 받은 게시글 저장
        try{
            // Query 생성
            String query = "INSERT INTO " + postName + "(title, content, sort, user_uid)"
                    + " VALUES('" + post.getTitle()
                    + "','" + post.getContent()
                    + "','" + post.getSort()
                    + "'," + post.getUser().getUid() + ");";
            // Query 실행
            entityManager.createNativeQuery(query).executeUpdate();
            transaction.commit();
            entityManager.close();
        // 예외 발생 시 로그 출력 후 rollback
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace()[0]);
            transaction.rollback();
            entityManager.close();
            throw new Exception();
        }
    }

    /** 게시판에 있는 하나의 게시글 조회하는 메서드
     * @param postName 게시판의 이름(영문명)
     * @param uid 게시글의 uid
     * @return 조회한 게시글 반환
     * @throws NoResultException 조회한 게시글이 존재하지 않는 경우 발생
     * @throws NonUniqueResultException 조회한 게시글이 두 개 이상인 경우 발생
     * @throws Exception 그 외의 예상하지 못한 오류 발생
     */
    public Post readPost (String postName, int uid) throws Exception {
        // Transaction 생성
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        transaction.begin();
        // 반환하기 위한 Post 생성
        Post post = new Post();
        try{
            // 게시판 이름에 따른 조회를 위해 query String 생성
            String query = "SELECT " + postName + ".uid," +
                    " title," +
                    " content," +
                    " write_date AS writeDate," +
                    " modify_date AS modifyDate," +
                    " view_count AS viewCount," +
                    " comment_count AS commentCount," +
                    " recommend_count AS recommendCount," +
                    " sort," +
                    " deleteyn," +
                    " user.uid," +
                    " user.id," +
                    " user.pw," +
                    " user.nick," +
                    " user.email," +
                    " user.auth," +
                    " user.signup_date AS signupDate," +
                    " user.account_state AS accountState" +
                    " FROM " + postName +
                    " JOIN user ON " + postName + ".user_uid = user.uid " +
                    "WHERE " + postName + ".uid = " + uid +";";
            // 생성한 query로 조회, 결과가 없거나(NoResultException) 여러 개일 경우(NonUniqueResultException) 오류 발생
            Object[] result = (Object[]) entityManager.createNativeQuery(query).getSingleResult();
            post.setUid((Integer) result[0]);
            post.setTitle((String) result[1]);
            post.setContent((String) result[2]);
            post.setWriteDate(((Timestamp) result[3]).toLocalDateTime());
            post.setModifyDate(((Timestamp) result[4]).toLocalDateTime());
            post.setViewCount((Integer) result[5]);
            post.setCommentCount((Integer) result[6]);
            post.setRecommendCount((Integer) result[7]);
            post.setSort((String) result[8]);
            post.setDeleteyn((String) result[9]);

            User user = new User();
            user.setUid((Integer) result[10]);
            user.setId((String) result[11]);
            user.setPw((String) result[12]);
            user.setNick((String) result[13]);
            user.setEmail((String) result[14]);
            user.setAuth((String) result[15]);
            user.setSignupDate(((Timestamp) result[16]).toLocalDateTime());
            user.setAccountState((String) result[17]);
            post.setUser(user);
            transaction.commit();
            entityManager.close();
            return post;
        // 조회한 결과 값이 없을 때 발생
        }catch(NoResultException e){
            transaction.rollback();
            entityManager.close();
            throw new NoResultException();
        // 조회한 결과 값이 두 개 이상일 때 발생
        }catch(NonUniqueResultException e){
            transaction.rollback();
            entityManager.close();
            throw new NonUniqueResultException();
        // 그 외의 예상하지 못한 오류일 때 처리
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace()[0]);
            transaction.rollback();
            entityManager.close();
            throw new Exception(e);
        }
    }

    /** 게시판에 있는 게시글을 수정하는 메서드
     * @param postName 게시판의 이름(영문명)
     * @param post 게시글의 uid
     * @throws Exception 예상하지 못한 오류 발생
     */
    public void updatePost (String postName, Post post) throws Exception {
        // Transaction 생성
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        transaction.begin();
        try{
            // 게시글을 수정하기 위한 Query 작성
            String query = "UPDATE " + postName
                    + " SET title = '" + post.getTitle()
                    + "', content = '" + post.getContent()
                    + "', sort = '" + post.getSort()
                    + "' WHERE uid = " + post.getUid() + ";";
            // 게시글 수정 실행
            entityManager.createNativeQuery(query).executeUpdate();
            transaction.commit();
            entityManager.close();
        // 예상하지 못한 오류 발생 시 로그 출력 및 throw 처리
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace());
            transaction.rollback();
            entityManager.close();
            throw new Exception();
        }
    }

    /** 게시판에 있는 게시글을 삭제하는 메서드
     * @param postName 게시판의 이름(영문명)
     * @param uid 게시글의 uid
     * @throws Exception 예상하지 못한 오류 발생
     */
    public void deletePost (String postName, int uid) throws Exception {
        // Transaction 생성
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        transaction.begin();
        try{
            // Query 생성
            String query = "UPDATE " + postName
                    + " SET deleteyn = 'y'"
                    + " WHERE uid = " + uid + ";";
            // Query 실행
            entityManager.createNativeQuery(query).executeUpdate();
            transaction.commit();
            entityManager.close();
        // 예상하지 못한 오류 발생 시 로그 출력 후 throw 처리
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace());
            transaction.rollback();
            entityManager.close();
            throw new Exception();
        }
    }

    /** 신규 게시판 생성 요청 시 새로운 table 생성 메서드
     * @param postName 생성할 게시판의 이름(영문명)
     * @throws Exception 예상하지 못한 오류 발생
     */
    public void createPostTable (String postName) throws Exception {
        // Transaction 시작
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        transaction.begin();
        try {
            // 게시판 table 생성 Query문 생성
            String query = "CREATE TABLE "+ postName +
                    "(uid INT PRIMARY KEY AUTO_INCREMENT," +
                    "title VARCHAR(255) NOT NULL," +
                    "content LONGTEXT NOT NULL," +
                    "write_date TIMESTAMP NOT NULL DEFAULT NOW()," +
                    "modify_date TIMESTAMP NOT NULL DEFAULT NOW()," +
                    "view_count INT NOT NULL DEFAULT (0)," +
                    "comment_count INT NOT NULL DEFAULT (0)," +
                    "recommend_count INT NOT NULL DEFAULT (0)," +
                    "sort VARCHAR(255) NOT NULL DEFAULT ('기타')," +
                    "deleteyn VARCHAR(10) NOT NULL DEFAULT ('n')," +
                    "user_uid INT," +
                    "FOREIGN KEY (user_uid) REFERENCES user(uid));";
            // executeUpdate를 통한 CREATE문 실행
            entityManager.createNativeQuery(query).executeUpdate();
            // 정상 실행된 경우 저장
            transaction.commit();
            entityManager.close();
        // 코드 실행 중 오류가 발생했을 경우 로그 출력 후 throw 처리
        } catch (Exception e) {
            log.error("Exception [Err_Msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace()[0]);
            // Transaction 되돌리기
            transaction.rollback();
            entityManager.close();
            // 예외 throw 처리
            throw new Exception();
        }
    }

    /** comment_count 수정 메서드
     * @param count 댓글 수
     * @param postName 게시판 이름(영문명)
     * @param postNum 게시글 uid
     * @throws Exception 예상하지 못한 오류 발생
     */
    public void updateCommentCount (int count, String postName, int postNum) throws Exception {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        transaction.begin();
        try{
            String query = "UPDATE " + postName + " SET comment_count = " + count + " WHERE uid = " + postNum + ";";
            entityManager.createNativeQuery(query).executeUpdate();
            transaction.commit();
            entityManager.close();
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace());
            transaction.rollback();
            entityManager.close();
            throw new Exception();
        }
    }

    /** recommend_count 수정 메서드
     * @param count 추천 수
     * @param postName 게시판 이름(영문명)
     * @param postNum 게시글 uid
     * @throws Exception 예상하지 못한 오류 발생
     */
    public void updateRecommendCount (int count, String postName, int postNum) throws Exception {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        transaction.begin();
        try{
            String query = "UPDATE " + postName + " SET recommend_count = " + count + " WHERE uid = " + postNum + ";";
            entityManager.createNativeQuery(query).executeUpdate();
            transaction.commit();
            entityManager.close();
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace());
            transaction.rollback();
            entityManager.close();
            throw new Exception();
        }
    }

    /** view_count 수정 메서드
     * @param count 조회 수
     * @param postName 게시판 이름(영문명)
     * @param postNum 게시글 uid
     * @throws Exception 예상하지 못한 오류 발생
     */
    public void updateViewCount (int count, String postName, int postNum) throws Exception {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        transaction.begin();
        try{
            String query = "UPDATE " + postName + " SET view_count = " + count + " WHERE uid = " + postNum + ";";
            entityManager.createNativeQuery(query).executeUpdate();
            transaction.commit();
            entityManager.close();
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace());
            transaction.rollback();
            entityManager.close();
            throw new Exception();
        }
    }
}