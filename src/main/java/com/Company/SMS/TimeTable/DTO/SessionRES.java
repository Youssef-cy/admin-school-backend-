package com.Company.SMS.TimeTable.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SessionRES {

    private Long id;
    private Long courseId;
    private String className;
    private String courseName;
    private String teacherName;
    private Long dayOfWeek;
    private LocalTime startAt;
    private LocalTime endAt;
}