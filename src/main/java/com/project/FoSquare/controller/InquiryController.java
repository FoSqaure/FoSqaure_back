package com.project.FoSquare.controller;

import com.project.FoSquare.domain.Inquiry;
import com.project.FoSquare.domain.User;
import com.project.FoSquare.dto.CreateInquiryDTO;
import com.project.FoSquare.service.InquiryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class InquiryController {
    private InquiryService inquiryService;

    @Autowired
    public InquiryController(InquiryService inquiryService) {
        this.inquiryService = inquiryService;
    }

    @PostMapping("/inquiry")
    public ResponseEntity<?> saveInquiry (@RequestBody CreateInquiryDTO inquiryDTO, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if(session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인을 해주세요.");
        }
        if(inquiryDTO.getTitle() == null || inquiryDTO.getTitle().isBlank()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("제목을 입력해주세요.");
        }
        if(inquiryDTO.getContent() == null || inquiryDTO.getContent().isBlank()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("내용을 입력해주세요.");
        }
        Inquiry inquiry = new Inquiry();
        inquiry.setTitle(inquiryDTO.getTitle());
        inquiry.setContent(inquiryDTO.getContent());
        User user = new User();
        user.setUid((int) session.getAttribute("userUid"));
        inquiry.setUser(user);
        try{
            inquiryService.saveInquiry(inquiry);
            return ResponseEntity.status(HttpStatus.OK).body("문의가 등록되었습니다.");
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("서버에 오류가 발생했습니다.");
        }
    }
}
