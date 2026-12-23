package com.Company.SMS.Grades.Controller;

import com.Company.SMS.Grades.DTO.GradeREQ;
import com.Company.SMS.Grades.DTO.GradeRES;
import com.Company.SMS.Grades.Service.GradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/API/Grade")
public class GradeController {

    @Autowired
    private GradeService gradeService;


    @GetMapping
    public List<GradeRES> getAllGrades() {
        return gradeService.findAll();
    }


    @PostMapping
    public void saveGrade(@RequestBody GradeREQ grade) {
        gradeService.addGrade(grade);
    }
}
