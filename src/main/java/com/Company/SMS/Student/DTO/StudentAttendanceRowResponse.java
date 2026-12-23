package com.Company.SMS.Student.DTO;

import com.Company.SMS.TimeTable.DTO.SessionAttendanceResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StudentAttendanceRowResponse {
    private Long studentId;
    private String fullName;
    private String initials;
    private String className;
    private List<SessionAttendanceResponse> sessions;
}
