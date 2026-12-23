package com.Company.SMS.Report.Service;

import com.Company.SMS.Repository.ReportRepo;
import com.Company.SMS.Report.DTO.ReportRES;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReportService {

    @Autowired
    ReportRepo reportRepo;

    public List<ReportRES> findAll() {
        return reportRepo.findAllReports();
    }

}
