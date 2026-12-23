package com.Company.SMS.Dashboard.Controller;

import com.Company.SMS.Dashboard.DTO.DashboardRes;
import com.Company.SMS.Dashboard.Service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/API/Dashboard")
public class DashBoardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping
    public DashboardRes Dashboard() {
        return dashboardService.getData();
    }
}
