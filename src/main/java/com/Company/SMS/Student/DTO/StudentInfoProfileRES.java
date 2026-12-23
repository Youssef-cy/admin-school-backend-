package com.Company.SMS.Student.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentInfoProfileRES {
    private String firstName;
    private String lastName;
    private String email;
    private LocalDate birthday;
    private char gender;
    private Long studentId;
    private Long nationalId;
    private String className;
    private String gradeName;
    private java.util.List<ExamMarkDTO> examMarks;
    private java.util.List<AttendanceDTO> attendanceHistory;
    private Double attendanceRate;

    public StudentInfoProfileRES(String firstName, String lastName, String email, LocalDate birthday, char gender, Long studentId, Long nationalId, String className, String gradeName) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.birthday = birthday;
        this.gender = gender;
        this.studentId = studentId;
        this.nationalId = nationalId;
        this.className = className;
        this.gradeName = gradeName;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ExamMarkDTO {
        private String examName;
        private String subject;
        private Double mark;
        private Double maxMark;
        private String date;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AttendanceDTO {
        private String date;
        private String status;
    }
}
