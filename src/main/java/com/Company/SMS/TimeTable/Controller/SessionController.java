package com.Company.SMS.TimeTable.Controller;

import com.Company.SMS.Classes.DTO.ClassRes;
import com.Company.SMS.Classes.Service.ClassService;
import com.Company.SMS.TimeTable.DTO.SessionREQ;
import com.Company.SMS.TimeTable.DTO.SessionRES;
import com.Company.SMS.TimeTable.DTO.TeacherListRES;
import com.Company.SMS.TimeTable.Service.SessionsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/API/Sessions")
@CrossOrigin("*")
public class SessionController {

    @Autowired
    private SessionsService sessions;
    @Autowired
    private ClassService classes;

    // ========================= GET ALL SESSIONS =========================
    @GetMapping("/")
    public ResponseEntity<List<SessionRES>> getAllSessions(
            @RequestParam Long classId) {

        List<SessionRES> list = sessions.allSessions(classId);
        return ResponseEntity.ok(list);
    }

    // ========================= GET TEACHERS =========================
    @GetMapping("/Teachers")
    public ResponseEntity<List<TeacherListRES>> getAllTeacherList() {

        List<TeacherListRES> teachers = sessions.AllTeacherList();
        return ResponseEntity.ok(teachers);
    }

    // ========================= ADD SESSION =========================
    @PostMapping("/Add")
    public ResponseEntity<SessionRES> addSession(
            @RequestBody SessionREQ request) {

        SessionRES response = sessions.addSession(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    // ========================= SAVE ALL SESSIONS =========================
    @PostMapping("/SaveAll")
    public ResponseEntity<List<SessionRES>> saveAllSessions(
            @RequestParam Long classId,
            @RequestBody List<SessionREQ> requests) {

        List<SessionRES> response = sessions.saveAllSessions(classId, requests);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/Class")
    public List<ClassRes> getAllClasses() {
        return classes.findAllClass();
    }

    // ========================= CLEAR ALL SESSIONS FOR A CLASS =========================
    @DeleteMapping("/ClearAll")
    public ResponseEntity<Void> clearAll(@RequestParam Long classId) {
        sessions.clearAllByClass(classId);
        return ResponseEntity.noContent().build();
    }

    // ========================= DELETE SINGLE SESSION =========================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSession(@PathVariable Long id) {
        sessions.deleteSession(id);
        return ResponseEntity.noContent().build();
    }

}