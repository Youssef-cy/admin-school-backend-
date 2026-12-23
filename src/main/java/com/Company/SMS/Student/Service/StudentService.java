package com.Company.SMS.Student.Service;

import com.Company.SMS.Repository.AttendanceRepo;
import com.Company.SMS.Repository.MarkRepo;
import com.Company.SMS.Repository.StudentRepo;
import com.Company.SMS.Student.DTO.StudentInfoProfileRES;
import com.Company.SMS.Student.DTO.StudentRES;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {
    @Autowired
    StudentRepo studentRepo;
    @Autowired
    AttendanceRepo attendanceRepo;
    @Autowired
    MarkRepo markRepo;

    public long sumOfStudent() {
        return studentRepo.count();
    }

    public List<StudentRES> students() {
        return studentRepo.allStudents();

    }


    public StudentInfoProfileRES profile(Long id) {
        StudentInfoProfileRES profile = studentRepo.getProfile(id);
        if (profile != null) {
            // Fetch and map Marks
            List<com.Company.SMS.Entities.Mark> marks = markRepo.findByStudentId(id);
            List<StudentInfoProfileRES.ExamMarkDTO> examMarks = new java.util.ArrayList<>();
            for (com.Company.SMS.Entities.Mark m : marks) {
                String examName = m.getType() != null ? m.getType().getType() : "Exam";
                String subject = m.getCourse() != null ? m.getCourse().getCourseName() : "—";
                String date = m.getCreatedAt() != null ? m.getCreatedAt().toString() : "—";
                examMarks.add(new StudentInfoProfileRES.ExamMarkDTO(examName, subject, m.getScore(), m.getMaxScore(), date));
            }
            profile.setExamMarks(examMarks);

            // Fetch and map Attendance
            List<com.Company.SMS.Entities.Attendance> attendanceList = attendanceRepo.findByStudentId(id);
            List<StudentInfoProfileRES.AttendanceDTO> attendanceHistory = new java.util.ArrayList<>();
            int total = attendanceList.size();
            int present = 0;
            for (com.Company.SMS.Entities.Attendance a : attendanceList) {
                String statusStr = "Present";
                if (a.getStatus() != null) {
                    if (a.getStatus() == 'A' || a.getStatus().toString().equalsIgnoreCase("A")) {
                        statusStr = "Absent";
                    } else if (a.getStatus() == 'E' || a.getStatus().toString().equalsIgnoreCase("E")) {
                        statusStr = "Excused";
                    } else if (a.getStatus() == 'P' || a.getStatus().toString().equalsIgnoreCase("P")) {
                        present++;
                    }
                } else {
                    present++; // default to Present
                }
                String dateStr = a.getAttendanceDate() != null ? a.getAttendanceDate().toString() : (a.getDateTime() != null ? a.getDateTime().toLocalDate().toString() : "—");
                attendanceHistory.add(new StudentInfoProfileRES.AttendanceDTO(dateStr, statusStr));
            }
            profile.setAttendanceHistory(attendanceHistory);

            double rate = total > 0 ? (double) present * 100.0 / total : 100.0;
            profile.setAttendanceRate(Math.round(rate * 10.0) / 10.0);
        }
        return profile;
    }


}

