package com.Company.SMS.Student.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TopStudentRES {
    private Long gradeId;
    private String gradeName;
    private Long studentId;
    private String studentName;
    private Double totalScore;
}
