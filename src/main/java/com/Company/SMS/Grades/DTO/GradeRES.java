package com.Company.SMS.Grades.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GradeRES {
    private Long id;
    private String grade;
    private Long year;
    private String term;

}
