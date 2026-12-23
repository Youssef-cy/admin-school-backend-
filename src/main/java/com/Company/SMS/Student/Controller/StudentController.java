package com.Company.SMS.Student.Controller;

import com.Company.SMS.Student.DTO.StudentInfoProfileRES;
import com.Company.SMS.Student.DTO.StudentRES;
import com.Company.SMS.Student.Service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/API/Student")
public class StudentController {

    @Autowired
    StudentService studentService;

    @GetMapping
    public ResponseEntity<List<StudentRES>> getStudents() {
        List<StudentRES> Students = studentService.students();
        return ResponseEntity.ok(Students);
    }


    @GetMapping("/Profile/{id}")
    public StudentInfoProfileRES getProfile(@PathVariable Long id) {
        return studentService.profile(id);
    }

}

