package com.Company.SMS.Classes.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClassREQ {

    private String className;
    private Long gradeId;
    private Long capacity;


}
