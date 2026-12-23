package com.Company.SMS.Workers.DTO;

import com.Company.SMS.Shared.UserResPost;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OverDataRES {

    private Long totalEmployees;
    private Long activeEmployees;
    private Long onLeave;
    private Long totalTeacher;
    private List<UserResPost> employeesList;
}

