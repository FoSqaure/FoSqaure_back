package com.project.FoSquare.service;

import com.project.FoSquare.domain.Inquiry;
import com.project.FoSquare.repository.InquiryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class InquiryService {
    private InquiryRepository inquiryRepository;

    @Autowired
    public InquiryService(InquiryRepository inquiryRepository) {
        this.inquiryRepository = inquiryRepository;
    }

    public void saveInquiry (Inquiry inquiry) throws Exception {
        try {
            inquiryRepository.save(inquiry);
        }catch (Exception e){
            log.error("Exception [Err_msg] : {}", e.getMessage());
            log.error("Exception [Err_Location] : {}", e.getStackTrace());
            throw new Exception();
        }
    }
}