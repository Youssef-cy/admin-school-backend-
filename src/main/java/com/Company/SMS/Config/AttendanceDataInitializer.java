package com.Company.SMS.Config;

import com.Company.SMS.Entities.*;
import com.Company.SMS.Entities.Class;
import com.Company.SMS.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Component
public class AttendanceDataInitializer implements CommandLineRunner {

    @Autowired
    private AttendanceRepo attendanceRepo;

    @Autowired
    private StudentRepo studentRepo;

    @Autowired
    private SessionsRepo sessionsRepo;

    @Autowired
    private ClassRepo classRepo;

    @Autowired
    private CourseRepo courseRepo;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("Starting Timetable and Attendance database seeding...");

        // 1. Redesign/Seed Timetable Sessions (8 periods per day for every class)
        List<Class> classes = classRepo.findAll();
        List<Course> allCourses = courseRepo.findAll();

        LocalTime[] startTimes = {
                LocalTime.of(8, 0), LocalTime.of(9, 15), LocalTime.of(10, 30), LocalTime.of(11, 45),
                LocalTime.of(13, 0), LocalTime.of(14, 15), LocalTime.of(15, 30), LocalTime.of(16, 45)
        };
        LocalTime[] endTimes = {
                LocalTime.of(9, 0), LocalTime.of(10, 15), LocalTime.of(11, 30), LocalTime.of(12, 45),
                LocalTime.of(14, 0), LocalTime.of(15, 15), LocalTime.of(16, 30), LocalTime.of(17, 45)
        };

        Random random = new Random(42);
        int sessionsCreated = 0;

        for (Class clazz : classes) {
            // Find courses matching this class's grade
            List<Course> gradeCourses = allCourses.stream()
                    .filter(c -> c.getGrade() != null && clazz.getGrade() != null && c.getGrade().getId().equals(clazz.getGrade().getId()))
                    .collect(Collectors.toList());

            if (gradeCourses.isEmpty()) {
                gradeCourses = allCourses; // Fallback to all courses if none matches grade
            }
            if (gradeCourses.isEmpty()) {
                continue; // No courses available to seed
            }

            for (long day = 1; day <= 5; day++) {
                for (int period = 1; period <= 8; period++) {
                    // Check if session already exists
                    List<Session> existing = sessionsRepo.findAllByClassFieldId(clazz.getId());
                    final long targetDay = day;
                    final int targetPeriod = period;
                    boolean sessionExists = existing.stream().anyMatch(s ->
                            s.getDayOfWeek() == targetDay &&
                                    s.getPeriodNumber() != null &&
                                    s.getPeriodNumber() == targetPeriod
                    );

                    if (!sessionExists) {
                        Session session = new Session();
                        session.setClassField(clazz);
                        session.setDayOfWeek(day);
                        session.setPeriodNumber(period);
                        session.setStartAt(startTimes[period - 1]);
                        session.setEndAt(endTimes[period - 1]);
                        session.setUpdatedAt(LocalDate.now());

                        // Select a course randomly from grade courses
                        Course selectedCourse = gradeCourses.get(random.nextInt(gradeCourses.size()));
                        session.setCourse(selectedCourse);

                        sessionsRepo.save(session);
                        sessionsCreated++;
                    }
                }
            }
        }
        System.out.println("Timetable seeding complete. Created " + sessionsCreated + " sessions.");

        // 2. Redesign/Seed Attendance Records (for every student, every scheduled session of the current week)
        List<Student> students = studentRepo.findAll();
        List<Session> allSessions = sessionsRepo.findAll();

        LocalDate today = LocalDate.now();
        LocalDate startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        int attendanceCreated = 0;

        for (int dayOffset = 0; dayOffset < 5; dayOffset++) {
            LocalDate date = startOfWeek.plusDays(dayOffset);
            long dayOfWeekVal = date.getDayOfWeek().getValue();

            for (Session session : allSessions) {
                if (session.getDayOfWeek() != dayOfWeekVal) {
                    continue;
                }

                // Check and populate attendance for every student in this session's class
                for (Student student : students) {
                    if (student.getStudentClass() == null ||
                            !student.getStudentClass().getId().equals(session.getClassField().getId())) {
                        continue;
                    }

                    LocalDateTime dayStart = date.atStartOfDay();
                    LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

                    boolean exists = attendanceRepo.findByStudentAndSessionOnDate(
                            student.getStudent_id(), session.getId(), date, dayStart, dayEnd).isPresent();

                    if (!exists) {
                        Attendance record = new Attendance();
                        record.setStudent(student);
                        record.setSession(session);
                        record.setAttendanceDate(date);
                        record.setDateTime(date.atTime(session.getStartAt()));

                        // 80% Present, 10% Absent, 5% Late, 5% Excused
                        int r = random.nextInt(100);
                        if (r < 80) {
                            record.setStatus('P');
                        } else if (r < 90) {
                            record.setStatus('A');
                        } else if (r < 95) {
                            record.setStatus('L');
                        } else {
                            record.setStatus('E');
                        }

                        attendanceRepo.save(record);
                        attendanceCreated++;
                    }
                }
            }
        }
        System.out.println("Attendance seeding complete. Created " + attendanceCreated + " attendance records.");
    }
}
