package com.Company.SMS.Dashboard.DTO;

import com.Company.SMS.Attendance.DTO.AttendanceChartRES;
import com.Company.SMS.Exams.DTO.ExamRES;
import com.Company.SMS.Grades.DTO.GradeAverageRES;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardRes {
    private Long absentForStudents;
    private Long countExams;
    private Long totalTopStudents;
    private Long totalLowStudents;
    private List<GradeAverageRES> averageGrades;
    private List<AttendanceChartRES> attendanceChart;
    private List<ExamRES> exams;
    private Long totalStudents;
    private Long presentStudents;
}

