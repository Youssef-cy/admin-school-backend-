package com.Company.SMS.TimeTable.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TeacherListRES {
    private Long id;
    private String courseName;
    private String teacherName;
}
