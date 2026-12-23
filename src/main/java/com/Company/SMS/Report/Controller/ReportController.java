package com.Company.SMS.Report.Controller;

import com.Company.SMS.Report.DTO.CustomReportRequest;
import com.Company.SMS.Report.DTO.ReportRES;
import com.Company.SMS.Report.Service.CustomReportService;
import com.Company.SMS.Report.Service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("API/Report")
public class ReportController {

    @Autowired
    ReportService reportService;

    @Autowired
    private CustomReportService customReportService;

    @GetMapping
    public List<ReportRES> findAll() {
        return reportService.findAll();
    }

    @org.springframework.web.bind.annotation.PostMapping("/Custom")
    public Object generateCustomReport(
            @org.springframework.web.bind.annotation.RequestBody CustomReportRequest req,
            jakarta.servlet.http.HttpServletResponse response) {
        return customReportService.generateReport(req, response);
    }

}
