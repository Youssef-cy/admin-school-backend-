package com.Company.SMS.Repository;

import com.Company.SMS.TimeTable.DTO.SessionRES;
import com.Company.SMS.TimeTable.DTO.TeacherListRES;
import com.Company.SMS.Entities.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SessionsRepo extends JpaRepository<Session, Long> {

    // ========================= GET ALL SESSIONS =========================

    @Query("""
                SELECT new com.Company.SMS.TimeTable.DTO.SessionRES(
                    s.id,
                    s.course.id,
                    s.classField.name,
                    s.course.courseName,
                    s.course.teacher.user.firstName,
                    s.dayOfWeek,
                    s.startAt,
                    s.endAt
                )
                FROM Session s
                WHERE s.classField.id = :classId
            """)
    List<SessionRES> findAllSessionsByClassId(@Param("classId") Long classId);

    List<Session> findAllByClassFieldId(Long classId);

    @Query("SELECT s FROM Session s WHERE s.course.teacher.id = :teacherId")
    List<Session> findAllByTeacherId(@Param("teacherId") Long teacherId);

    // ========================= GET TEACHERS =========================

    @Query("""
                SELECT new com.Company.SMS.TimeTable.DTO.TeacherListRES(
                    c.id,
                    c.courseName,
                    c.teacher.user.firstName
                )
                FROM Course c
            """)
    List<TeacherListRES> findAllTeacherList();

    List<Session> findByClassField_IdAndDayOfWeekOrderByPeriodNumberAsc(Long classId, Long dayOfWeek);
}