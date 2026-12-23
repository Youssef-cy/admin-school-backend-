package com.Company.SMS.Repository;

import com.Company.SMS.Materials.DTO.MaterialRes;
import com.Company.SMS.Entities.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepo extends JpaRepository<Course, Long> {

    // return all materials
    @Query("""
                SELECT new com.Company.SMS.Materials.DTO.MaterialRes(
                    g.id,
                    g.name,
                    t.id,
                    t.term,
                    c.id,
                    c.courseName,
                    c.teacher.user.firstName,
                    c.materials,
                    c.courseType
                )
                FROM Course c
                JOIN c.grade g
                join c.term t
            """)
    List<MaterialRes> findMaterials();

    List<Course> findByTeacher_User_UserId(Long userId);
}
