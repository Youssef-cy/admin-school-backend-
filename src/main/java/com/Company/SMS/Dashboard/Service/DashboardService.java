package com.Company.SMS.Dashboard.Service;

import com.Company.SMS.Attendance.Service.AttendanceService;
import com.Company.SMS.Dashboard.DTO.DashboardRes;
import com.Company.SMS.Exams.Service.ExamService;
import com.Company.SMS.Grades.Service.GradeService;
import com.Company.SMS.Marks.Service.MarksService;
import com.Company.SMS.Student.Service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final StudentService studentService;
    private final AttendanceService attendanceService;
    private final MarksService marksService;
    private final ExamService examService;
    private final GradeService gradeService;

    public DashboardRes getData() {
        Long absent = attendanceService.getAttendanceStats();
        Long total = studentService.sumOfStudent();
        Long present = Math.max(0L, total - (absent != null ? absent : 0L));

        return new DashboardRes(
                absent,
                examService.countOfExams(),
                marksService.countOfBestStudents(),
                marksService.getFailedStudentsCount(),
                gradeService.getAverageGradesByGrade(),
                attendanceService.getAttendanceChart(),
                examService.getExamForThisWeek(),
                total,
                present
        );
    }
}
