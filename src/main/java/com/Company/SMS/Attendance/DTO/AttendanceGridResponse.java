package com.Company.SMS.Attendance.DTO;

import com.Company.SMS.Student.DTO.StudentAttendanceRowResponse;
import com.Company.SMS.TimeTable.DTO.SessionAttendanceResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AttendanceGridResponse {
    private Long classId;
    private String className;
    private LocalDate date;
    private int studentCount;
    private List<SessionAttendanceResponse> sessions; // column headers (one per period)
    private List<StudentAttendanceRowResponse> rows;
}
