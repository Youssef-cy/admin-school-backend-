package com.Company.SMS.Teacher.Service;

import com.Company.SMS.Repository.*;
import com.Company.SMS.Shared.EmailAndPasswordService;
import com.Company.SMS.Shared.UserResPost;
import com.Company.SMS.Teacher.DTO.TeacherProfileDTO;
import com.Company.SMS.Teacher.DTO.TeacherREQ;
import com.Company.SMS.Teacher.DTO.TeacherRES;
import com.Company.SMS.Entities.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class TeacherService {

    @Autowired
    TeacherRepo teacherRepo;
    @Autowired
    CourseRepo courseRepo;
    @Autowired
    RoleRepo roleRepo;
    @Autowired
    GradeRepo gradeRepo;
    @Autowired
    UserRepo userRepo;
    @Autowired
    TermRepo termRepo;

    @Autowired
    EmailAndPasswordService emailAndPasswordService;
    @Autowired
    org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public Long sumOfTeachers() {
        return teacherRepo.count();
    }

    @Transactional
    public TeacherRES addTeacher(TeacherREQ req) {
        Role role = roleRepo.findById(req.getRole())
                .orElseThrow(() -> new RuntimeException("Role not found"));

        User user = new User();
        user.setFirstName(req.getFirstName());
        user.setFirstNameInArabic(req.getFirstNameAnArabic());
        user.setLastName(req.getLastName());
        user.setLastNameInArabic(req.getLastNameAnArabic());
        user.setNationalNumber(req.getNationalId());
        user.setEmail(req.getEmail());

        String rawPassword = emailAndPasswordService.generatePassword();
        user.setPassword(passwordEncoder.encode(rawPassword));

        user.setAddress(req.getAddress());
        user.setGender(req.getGender());
        user.setNationality(req.getNationality());
        user.setBirthDate(req.getBirthDate());
        user.setRole(role);
        user.setIsDeleted(req.isDeleted());
        user.setReligion(req.getReligion());

        Teacher teacher = new Teacher();
        teacher.setUser(user);
        teacher.setEducation(req.getEducation());
        teacher.setEmploymentHistory(req.getEmployeeHistory());
        teacher.setNumberOfYearsOfExperience(req.getNumberYearsOfExperience());

        teacherRepo.save(teacher);

        java.util.List<Long> targetGradeIds = req.getGradeIds();
        if (targetGradeIds == null || targetGradeIds.isEmpty()) {
            if (req.getGradeId() != null) {
                targetGradeIds = java.util.List.of(req.getGradeId());
            } else {
                targetGradeIds = java.util.Collections.emptyList();
            }
        } else {
            targetGradeIds = targetGradeIds.stream().distinct().collect(java.util.stream.Collectors.toList());
        }

        String savedCourseName = req.getSubject();

        for (Long gId : targetGradeIds) {
            Grade grade = gradeRepo.findById(gId)
                    .orElseThrow(() -> new RuntimeException("Grade not found"));

            java.util.Set<Term> terms = grade.getTerms();
            if (terms != null && !terms.isEmpty()) {
                for (Term term : terms) {
                    Course course = new Course();
                    course.setTeacher(teacher);
                    course.setCourseName(req.getSubject());
                    course.setCourseType(req.getSubjectType());
                    course.setDescription(req.getSubjectDescription());
                    course.setGrade(grade);
                    course.setTerm(term);
                    course.setMaterials(req.getMaterials());
                    courseRepo.save(course);
                }
            } else {
                Term term = termRepo.findById(req.getTermId())
                        .orElseThrow(() -> new RuntimeException("term not found"));
                Course course = new Course();
                course.setTeacher(teacher);
                course.setCourseName(req.getSubject());
                course.setCourseType(req.getSubjectType());
                course.setDescription(req.getSubjectDescription());
                course.setGrade(grade);
                course.setTerm(term);
                course.setMaterials(req.getMaterials());
                courseRepo.save(course);
            }
        }

        emailAndPasswordService.sendPasswordEmail(rawPassword, user.getEmail());

        return new TeacherRES(
                teacher.getId(),
                user.getFirstName(),
                user.getEmail(),
                user.getPassword(),
                user.getRole().getRoleName(),
                savedCourseName,
                user.getIsDeleted());
    }

    @Transactional
    public TeacherRES updateTeacher(Long id, TeacherREQ req) {
        Teacher teacher = teacherRepo.findByUser_UserId(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        User user = teacher.getUser();

        Role role = roleRepo.findById(req.getRole())
                .orElseThrow(() -> new RuntimeException("Role not found"));

        user.setFirstName(req.getFirstName());
        user.setFirstNameInArabic(req.getFirstNameAnArabic());
        user.setLastName(req.getLastName());
        user.setLastNameInArabic(req.getLastNameAnArabic());
        user.setNationalNumber(req.getNationalId());
        user.setEmail(req.getEmail());
        if (req.getPassword() != null && !req.getPassword().trim().isEmpty()) {
            user.setPassword(req.getPassword());
        }
        user.setAddress(req.getAddress());
        user.setGender(req.getGender());
        user.setNationality(req.getNationality());
        user.setBirthDate(req.getBirthDate());
        user.setRole(role);
        user.setIsDeleted(req.isDeleted());
        user.setReligion(req.getReligion());

        teacher.setEducation(req.getEducation());
        teacher.setEmploymentHistory(req.getEmployeeHistory());
        teacher.setNumberOfYearsOfExperience(req.getNumberYearsOfExperience());

        userRepo.save(user);
        teacherRepo.save(teacher);

        // Delete old courses
        List<Course> existingCourses = courseRepo.findByTeacher_User_UserId(user.getUserId());
        if (!existingCourses.isEmpty()) {
            courseRepo.deleteAll(existingCourses);
        }

        // Add new courses
        java.util.List<Long> targetGradeIds = req.getGradeIds();
        if (targetGradeIds == null || targetGradeIds.isEmpty()) {
            if (req.getGradeId() != null) {
                targetGradeIds = java.util.List.of(req.getGradeId());
            } else {
                targetGradeIds = java.util.Collections.emptyList();
            }
        } else {
            targetGradeIds = targetGradeIds.stream().distinct().collect(java.util.stream.Collectors.toList());
        }

        String savedCourseName = req.getSubject();

        for (Long gId : targetGradeIds) {
            Grade grade = gradeRepo.findById(gId)
                    .orElseThrow(() -> new RuntimeException("Grade not found"));

            java.util.Set<Term> terms = grade.getTerms();
            if (terms != null && !terms.isEmpty()) {
                for (Term term : terms) {
                    Course course = new Course();
                    course.setTeacher(teacher);
                    course.setCourseName(req.getSubject());
                    course.setCourseType(req.getSubjectType());
                    course.setDescription(req.getSubjectDescription());
                    course.setGrade(grade);
                    course.setTerm(term);
                    course.setMaterials(req.getMaterials());
                    courseRepo.save(course);
                }
            } else {
                Term term = termRepo.findById(req.getTermId())
                        .orElseThrow(() -> new RuntimeException("term not found"));
                Course course = new Course();
                course.setTeacher(teacher);
                course.setCourseName(req.getSubject());
                course.setCourseType(req.getSubjectType());
                course.setDescription(req.getSubjectDescription());
                course.setGrade(grade);
                course.setTerm(term);
                course.setMaterials(req.getMaterials());
                courseRepo.save(course);
            }
        }

        return new TeacherRES(
                teacher.getId(),
                user.getFirstName(),
                user.getEmail(),
                user.getPassword(),
                user.getRole().getRoleName(),
                savedCourseName,
                user.getIsDeleted());
    }

    public List<Course> Profile(Long id) {
        log.info("Fetching profile for teacher user ID: {}", id);
        return courseRepo.findByTeacher_User_UserId(id);
    }

    public TeacherProfileDTO getTeacherProfile(Long id) {
        log.info("Fetching complete teacher profile DTO for ID: {}", id);
        Teacher teacher = teacherRepo.findByUser_UserId(id).orElse(null);

        User user;
        if (teacher != null) {
            user = teacher.getUser();
        } else {
            user = userRepo.findById(id)
                    .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                            org.springframework.http.HttpStatus.NOT_FOUND, "User not found"));
        }

        List<Course> courses = courseRepo.findByTeacher_User_UserId(user.getUserId());
        Course course = courses.isEmpty() ? null : courses.get(0);

        java.util.List<Long> gradeIds = new java.util.ArrayList<>();
        for (Course c : courses) {
            if (c.getGrade() != null && !gradeIds.contains(c.getGrade().getId())) {
                gradeIds.add(c.getGrade().getId());
            }
        }

        return TeacherProfileDTO.builder()
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .firstNameInArabic(user.getFirstNameInArabic())
                .lastName(user.getLastName())
                .lastNameInArabic(user.getLastNameInArabic())
                .nationalNumber(user.getNationalNumber())
                .email(user.getEmail())
                .address(user.getAddress())
                .gender(user.getGender())
                .birthDate(user.getBirthDate())
                .nationality(user.getNationality())
                .religion(user.getReligion())
                .roleId(user.getRole() != null ? user.getRole().getId() : null)
                .roleName(user.getRole() != null ? user.getRole().getRoleName() : null)
                .isDeleted(user.getIsDeleted())
                .teacherId(teacher != null ? teacher.getId() : null)
                .education(teacher != null ? teacher.getEducation() : null)
                .employmentHistory(teacher != null ? teacher.getEmploymentHistory() : null)
                .numberOfYearsOfExperience(teacher != null ? teacher.getNumberOfYearsOfExperience() : null)
                .courseId(course != null ? course.getId() : null)
                .subject(course != null ? course.getCourseName() : null)
                .subjectType(course != null ? course.getCourseType() : null)
                .subjectDescription(course != null ? course.getDescription() : null)
                .gradeId(course != null && course.getGrade() != null ? course.getGrade().getId() : null)
                .gradeName(course != null && course.getGrade() != null ? course.getGrade().getName() : null)
                .termId(course != null && course.getTerm() != null ? course.getTerm().getId() : null)
                .termName(course != null && course.getTerm() != null ? String.valueOf(course.getTerm().getTerm()) : null)
                .materials(course != null ? course.getMaterials() : null)
                .gradeIds(gradeIds)
                .build();
    }

    public List<UserResPost> getAllTeachers() {
        return userRepo.findAllTeachers();
    }

}
