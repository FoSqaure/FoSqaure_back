package com.project.FoSquare.controller;

import com.project.FoSquare.domain.Comment;
import com.project.FoSquare.domain.Report;
import com.project.FoSquare.domain.User;
import com.project.FoSquare.dto.ReportDTO;
import com.project.FoSquare.dto.SaveReportDTO;
import com.project.FoSquare.service.ReportService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class ReportController {
    public ReportService reportService;

    @Autowired
    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /** 게시글 신고 엔드포인트 */
    @PostMapping("/{postName}/{postNum}/report")
    public ResponseEntity<?> reportPost(@RequestBody SaveReportDTO saveReportDTO,
                                     @PathVariable(name = "postName") String postName,
                                     @PathVariable(name = "postNum") Integer postNum,
                                     HttpServletRequest request){
        HttpSession session = request.getSession();
        if(session == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("권한 없음");
        }
        Report report = new Report();
        report.setPostName(postName);
        report.setPostNum(postNum);

        User user = new User();
        user.setUid((int) session.getAttribute("userUid"));
        report.setUser(user);

        report.setContent(saveReportDTO.getContent());

        reportService.saveReportService(report);

        return ResponseEntity.status(HttpStatus.OK).body(report);
    }

    /** 댓글 신고 엔드포인트 */
    @PostMapping("/{postName}/{postNum}/{commentUid}/report")
    public ResponseEntity<?> reportComment(@RequestBody SaveReportDTO saveReportDTO,
                                           @PathVariable(name = "postName") String postName,
                                           @PathVariable(name = "postNum") Integer postNum,
                                           @PathVariable(name = "commentUid") Integer commentUid,
                                           HttpServletRequest request){
        HttpSession session = request.getSession();
        if(session == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("권한 없음");
        }
        Report report = new Report();
        report.setPostName(postName);
        report.setPostNum(postNum);

        // 임시 User
        User user = new User();
        user.setUid(2);

        report.setUser(user);

        // 임시 Comment
        Comment comment = new Comment();
        comment.setUid(commentUid);

        report.setComment(comment);

        report.setContent(saveReportDTO.getContent());

        reportService.saveReportService(report);

        return ResponseEntity.status(HttpStatus.OK).body(report);
    }

    /** 신고 번호(uid)로 신고 조회 엔드포인트 */
    @GetMapping("/report/{uid}")
    public ResponseEntity<?> findReport(@PathVariable(name = "uid") int uid){
        Report report = reportService.findReportService(uid);

        ReportDTO reportDTO = new ReportDTO();

        reportDTO.setContent(report.getContent());
        reportDTO.setUser(report.getUser().getNick());

        return ResponseEntity.status(HttpStatus.OK).body(reportDTO);
    }

    /** 신고 번호(uid)로 신고 삭제 엔드포인트 */
    @DeleteMapping("report/{uid}")
    public ResponseEntity<?> deleteReport(@PathVariable(name = "uid") int uid,
                                          HttpServletRequest request){
        HttpSession session = request.getSession();
        if(session == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인 세션 없음");
        }
        Report report = reportService.findReportService(uid);

        // 신고 user의 uid와 세션의 userUid가 같을 때 삭제
        if(report.getUser().getUid() != (int)session.getAttribute("userUid")){
            reportService.deleteReportService(report);
            return ResponseEntity.status(HttpStatus.OK).body("삭제 완료");
        }
        return null;
    }
}
