package com.Company.SMS.Teacher.Controller;

import com.Company.SMS.Shared.UserResPost;
import com.Company.SMS.Teacher.DTO.TeacherProfileDTO;
import com.Company.SMS.Teacher.DTO.TeacherREQ;
import com.Company.SMS.Teacher.DTO.TeacherRES;
import com.Company.SMS.Teacher.Service.TeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/API/Teacher")
@RequiredArgsConstructor
public class TeacherController {
    private final TeacherService teacherService;

    @PostMapping
    public TeacherRES CreateTeacher(@RequestBody TeacherREQ req) {
        return teacherService.addTeacher(req);
    }

    @GetMapping
    public java.util.List<UserResPost> getAllTeachers() {
        return teacherService.getAllTeachers();
    }

    @GetMapping("/Profile/{id}")
    public TeacherProfileDTO getTeacherProfile(@PathVariable Long id) {
        return teacherService.getTeacherProfile(id);
    }

    @GetMapping("/{id}")
    public TeacherProfileDTO getTeacherById(@PathVariable Long id) {
        return teacherService.getTeacherProfile(id);
    }

    @PutMapping("/{id}")
    public TeacherRES updateTeacher(@PathVariable Long id, @RequestBody TeacherREQ req) {
        return teacherService.updateTeacher(id, req);
    }
}
