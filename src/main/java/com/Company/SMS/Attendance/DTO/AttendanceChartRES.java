package com.Company.SMS.Attendance.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AttendanceChartRES {

    private Long dayOfWeek;
    private Long absentCount;

}
