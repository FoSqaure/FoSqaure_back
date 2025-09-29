package com.project.FoSquare.service;

import com.project.FoSquare.domain.Report;
import com.project.FoSquare.repository.ReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ReportService {
    ReportRepository reportRepository;

    @Autowired
    public ReportService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public Report findReportService(int uid){
        Optional<Report> foundReport = reportRepository.findById(uid);
        if(foundReport.isPresent()){
            Report report = foundReport.get();
            return report;
        }
        return null;
    }

    public void saveReportService(Report report){
        reportRepository.save(report);
    }

    public void deleteReportService(Report report){
        reportRepository.delete(report);
    }
}
