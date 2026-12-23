package com.Company.SMS.Repository;

import com.Company.SMS.Grades.DTO.GradeRES;
import com.Company.SMS.Entities.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GradeRepo extends JpaRepository<Grade, Long> {

    @Query("""
            
            select new com.Company.SMS.Grades.DTO.GradeRES(
                g.id,
                g.name,
                g.year,
                t.name
            
            )from Grade g
            join g.terms t
            
            """)
    List<GradeRES> findAllGrade();
}
