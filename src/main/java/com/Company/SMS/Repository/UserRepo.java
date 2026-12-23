package com.Company.SMS.Repository;

import com.Company.SMS.Shared.UserResPost;
import com.Company.SMS.Shared.WorkerInfo;
import com.Company.SMS.Entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {

    @Query("SELECT u FROM User u JOIN FETCH u.role WHERE u.email = :email")
    Optional<User> findByEmail(@Param("email") String email);


    // Get all employees
    @Query("""
            SELECT new com.Company.SMS.Shared.UserResPost(
                u.userId,
                u.firstName,
                u.email,
                u.role.roleName,
                u.isDeleted,
                c.courseName,
                null,
                null
            )
            FROM User u
            LEFT JOIN Teacher t ON t.user = u
            LEFT JOIN Course c ON c.teacher = t
            WHERE u.role.id IN (2, 5)
            """)
    List<UserResPost> findAllEmployees();


    // Get all teachers
    @Query("""
            SELECT new com.Company.SMS.Shared.UserResPost(
                u.userId,
                u.firstName,
                u.email,
                u.role.roleName,
                u.isDeleted,
                c.courseName,
                c.term.name,
                c.grade.name
            )
            FROM User u
            LEFT JOIN Teacher t ON t.user = u
            LEFT JOIN Course c ON c.teacher = t
            WHERE u.role.id = 2
            """)
    List<UserResPost> findAllTeachers();


    // Get all workers
    @Query("""
            SELECT new com.Company.SMS.Shared.UserResPost(
                u.userId,
                u.firstName,
                u.email,
                u.role.roleName,
                u.isDeleted,
                null,
                null,
                null
            )
            FROM User u
            WHERE u.role.id = 5
            """)
    List<UserResPost> findAllWorkers();


    @Query("""
            SELECT new com.Company.SMS.Shared.WorkerInfo(
                u.firstName,
                u.firstNameInArabic,
                u.lastName,
                u.lastNameInArabic,
                u.nationalNumber,
                u.email,
                u.password,
                u.address,
                u.gender,
                u.nationality,
                u.birthDate,
                u.role.id,
                u.isDeleted,
                u.religion
            )
            FROM User u
            WHERE u.userId = :UserId
            """)
    WorkerInfo getWorkerInfo(@Param("UserId") Long userId);


    // Count all employees
    @Query("""
            SELECT COUNT(u)
            FROM User u
            WHERE u.role.id IN (2, 5)
            """)
    Long countEmployees();


    // Count active users
    @Query("""
            SELECT COUNT(u)
            FROM User u
            WHERE u.isDeleted = false
            AND u.role.id IN (2, 5)
            """)
    Long countActiveUsers();


    // Count inactive users
    @Query("""
            SELECT COUNT(u)
            FROM User u
            WHERE u.isDeleted = true
            AND u.role.id IN (2, 5)
            """)
    Long countOnLeaveUsers();
}
