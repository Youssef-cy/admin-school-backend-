package com.Company.SMS.Teacher.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TeacherProfileDTO {

    // User information
    private Long userId;
    private String firstName;
    private String firstNameInArabic;
    private String lastName;
    private String lastNameInArabic;
    private Long nationalNumber;
    private String email;
    private String address;
    private Character gender;
    private LocalDate birthDate;
    private String nationality;
    private String religion;
    private Long roleId;
    private String roleName;
    private Boolean isDeleted;

    // Teacher information
    private Long teacherId;
    private String education;
    private String employmentHistory;
    private Long numberOfYearsOfExperience;

    // Course / Academic information
    private Long courseId;
    private String subject;
    private String subjectType;
    private String subjectDescription;
    private Long gradeId;
    private String gradeName;
    private Long termId;
    private String termName;
    private String materials;
    private java.util.List<Long> gradeIds;
}
