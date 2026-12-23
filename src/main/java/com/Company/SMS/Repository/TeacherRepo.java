package com.Company.SMS.Repository;

import com.Company.SMS.Entities.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TeacherRepo extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByUser_UserId(Long userId);


    @Query("""
            SELECT COUNT(t)
            FROM Teacher t
            
            WHERE t.user.isDeleted = true
            """)
    Long countOnLeaveTeacher();

}
