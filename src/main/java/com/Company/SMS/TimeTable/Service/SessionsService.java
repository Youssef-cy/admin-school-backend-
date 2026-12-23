package com.Company.SMS.TimeTable.Service;

import com.Company.SMS.Repository.*;
import com.Company.SMS.TimeTable.DTO.SessionREQ;
import com.Company.SMS.TimeTable.DTO.SessionRES;
import com.Company.SMS.TimeTable.DTO.TeacherListRES;
import com.Company.SMS.Entities.Class;
import com.Company.SMS.Entities.Course;
import com.Company.SMS.Entities.Grade;
import com.Company.SMS.Entities.Session;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class SessionsService {

    @Autowired
    private SessionsRepo repo;

    @Autowired
    private ClassRepo classRepo;

    @Autowired
    private CourseRepo courseRepo;
    @Autowired
    private GradeRepo gradeRepo;
    @Autowired
    private AttendanceRepo attendanceRepo;

    // ========================= GET ALL SESSIONS =========================

    public List<SessionRES> allSessions(@Param("classId") Long classId) {

        List<SessionRES> sessions = repo.findAllSessionsByClassId(classId);

        if (sessions == null || sessions.isEmpty()) {
            return Collections.emptyList();
        }

        return sessions;
    }

    private Integer determinePeriodNumber(java.time.LocalTime startAt) {
        if (startAt == null) return 1;
        int minutes = startAt.getHour() * 60 + startAt.getMinute();

        int[] targetMinutes = {
                480, // Period 1 (08:00)
                530, // Period 2 (08:50)
                580, // Period 3 (09:40)
                660, // Period 4 (11:00)
                710, // Period 5 (11:50)
                760, // Period 6 (12:40)
                830, // Period 7 (13:50)
                880  // Period 8 (14:40)
        };

        int closestPeriod = 1;
        int minDiff = Integer.MAX_VALUE;
        for (int i = 0; i < targetMinutes.length; i++) {
            int diff = Math.abs(minutes - targetMinutes[i]);
            if (diff < minDiff) {
                minDiff = diff;
                closestPeriod = i + 1;
            }
        }
        return closestPeriod;
    }

    // ========================= ADD SESSION =========================

    public SessionRES addSession(SessionREQ request) {

        Class classEntity = classRepo.findById(request.getClassid())
                .orElseThrow(() -> new EntityNotFoundException("Class not found"));

        Course course = courseRepo.findById(request.getCourseid())
                .orElseThrow(() -> new EntityNotFoundException("Course not found"));

        Integer periodNumber = determinePeriodNumber(request.getStartAt());
        Long dayOfWeek = request.getDayOfWeek().longValue();

        // 1. Check Class Schedule Conflict
        List<Session> existingSessions = repo.findAllByClassFieldId(request.getClassid());
        boolean hasClassConflict = existingSessions.stream().anyMatch(s ->
                s.getDayOfWeek().equals(dayOfWeek) &&
                        s.getPeriodNumber() != null &&
                        s.getPeriodNumber().equals(periodNumber)
        );
        if (hasClassConflict) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Class already has a session at this time."
            );
        }

        // 2. Check Teacher Schedule Conflict
        com.Company.SMS.Entities.Teacher teacher = course.getTeacher();
        List<Session> teacherSessions = repo.findAllByTeacherId(teacher.getId());
        boolean hasTeacherConflict = teacherSessions.stream().anyMatch(s ->
                s.getDayOfWeek().equals(dayOfWeek) &&
                        s.getPeriodNumber() != null &&
                        s.getPeriodNumber().equals(periodNumber)
        );
        if (hasTeacherConflict) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Teacher already has a session at this time."
            );
        }

        Session session = new Session();

        session.setClassField(classEntity);
        session.setCourse(course);

        session.setDayOfWeek(dayOfWeek);
        session.setPeriodNumber(periodNumber);
        session.setStartAt(request.getStartAt());
        session.setEndAt(request.getEndAt());

        session.setUpdatedAt(request.getUpdated());

        Session saved = repo.save(session);

        return new SessionRES(
                saved.getId(),
                saved.getCourse().getId(),
                saved.getClassField().getName(),
                saved.getCourse().getCourseName(),
                saved.getCourse().getTeacher().getUser().getFirstName(),
                saved.getDayOfWeek(),
                saved.getStartAt(),
                saved.getEndAt());
    }

    // ========================= SAVE ALL SESSIONS (BATCH UPDATE/DELETE)
    // =========================
    @Transactional
    public List<SessionRES> saveAllSessions(Long classId, List<SessionREQ> requests) {
        List<Session> existingSessions = repo.findAllByClassFieldId(classId);

        Map<Long, Session> existingMap = new HashMap<>();
        for (Session s : existingSessions) {
            existingMap.put(s.getId(), s);
        }

        List<Session> toSave = new ArrayList<>();
        Set<Long> processedKeys = new HashSet<>();

        for (SessionREQ req : requests) {
            Session session = null;
            Long currentSessionId = null;
            if (req.getId() != null) {
                session = existingMap.get(req.getId());
                if (session != null) {
                    processedKeys.add(req.getId());
                    currentSessionId = session.getId();
                }
            }

            Course course = courseRepo.findById(req.getCourseid())
                    .orElseThrow(() -> new EntityNotFoundException("Course not found"));

            Integer periodNumber = determinePeriodNumber(req.getStartAt());
            Long dayOfWeek = req.getDayOfWeek().longValue();

            // 1. Check Class Schedule Conflict (exclude current session being updated)
            final Long finalCurrentSessionId = currentSessionId;
            boolean hasClassConflict = existingSessions.stream().anyMatch(s ->
                    s.getDayOfWeek().equals(dayOfWeek) &&
                            s.getPeriodNumber() != null &&
                            s.getPeriodNumber().equals(periodNumber) &&
                            (!s.getId().equals(finalCurrentSessionId))
            );
            if (hasClassConflict) {
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.CONFLICT,
                        "Class already has a session at this time."
                );
            }

            // 2. Check Teacher Schedule Conflict (exclude current session being updated)
            com.Company.SMS.Entities.Teacher teacher = course.getTeacher();
            List<Session> teacherSessions = repo.findAllByTeacherId(teacher.getId());
            boolean hasTeacherConflict = teacherSessions.stream().anyMatch(s ->
                    s.getDayOfWeek().equals(dayOfWeek) &&
                            s.getPeriodNumber() != null &&
                            s.getPeriodNumber().equals(periodNumber) &&
                            (!s.getId().equals(finalCurrentSessionId))
            );
            if (hasTeacherConflict) {
                throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.CONFLICT,
                        "Teacher already has a session at this time."
                );
            }

            if (session != null) {
                session.setCourse(course);
                session.setDayOfWeek(dayOfWeek);
                session.setPeriodNumber(periodNumber);
                session.setStartAt(req.getStartAt());
                session.setEndAt(req.getEndAt());
                session.setUpdatedAt(req.getUpdated());
            } else {
                Class classEntity = classRepo.findById(req.getClassid())
                        .orElseThrow(() -> new EntityNotFoundException("Class not found"));
                session = new Session();
                session.setClassField(classEntity);
                session.setCourse(course);
                session.setDayOfWeek(dayOfWeek);
                session.setPeriodNumber(periodNumber);
                session.setStartAt(req.getStartAt());
                session.setEndAt(req.getEndAt());
                session.setUpdatedAt(req.getUpdated());
            }
            toSave.add(session);
        }

        for (Session s : existingSessions) {
            if (!processedKeys.contains(s.getId())) {
                // Nullify attendance references first to avoid FK constraint violation
                attendanceRepo.nullifySessionReferences(s.getId());
                repo.delete(s);
            }
        }

        List<Session> savedList = repo.saveAll(toSave);

        List<SessionRES> response = new ArrayList<>();
        for (Session saved : savedList) {
            response.add(new SessionRES(
                    saved.getId(),
                    saved.getCourse().getId(),
                    saved.getClassField().getName(),
                    saved.getCourse().getCourseName(),
                    saved.getCourse().getTeacher().getUser().getFirstName(),
                    saved.getDayOfWeek(),
                    saved.getStartAt(),
                    saved.getEndAt()));
        }
        return response;
    }

    // ========================= GET TEACHERS =========================

    public List<TeacherListRES> AllTeacherList() {

        List<TeacherListRES> teacherList = repo.findAllTeacherList();

        if (teacherList == null || teacherList.isEmpty()) {
            return Collections.emptyList();
        }

        return teacherList;
    }

    // ===============================grade====================

    public List<Grade> getAllGrades() {
        return gradeRepo.findAll();
    }

    // =====================class====================

    public List<Class> getAllClasses() {
        return classRepo.findAll();
    }

    // ========================= CLEAR ALL SESSIONS FOR A CLASS
    // =========================
    @Transactional
    public void clearAllByClass(Long classId) {
        List<Session> sessions = repo.findAllByClassFieldId(classId);
        for (Session s : sessions) {
            attendanceRepo.nullifySessionReferences(s.getId());
            repo.delete(s);
        }
    }

    // ========================= DELETE SINGLE SESSION =========================
    @Transactional
    public void deleteSession(Long id) {
        if (!repo.existsById(id)) {
            throw new EntityNotFoundException("Session not found");
        }
        attendanceRepo.nullifySessionReferences(id);
        repo.deleteById(id);
    }

}