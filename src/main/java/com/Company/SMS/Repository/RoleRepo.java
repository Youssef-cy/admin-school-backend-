package com.Company.SMS.Repository;

import com.Company.SMS.Roles.DTO.RoleRES;
import com.Company.SMS.Entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoleRepo extends JpaRepository<Role, Long> {
    @Query("""
            SELECT  new com.Company.SMS.Roles.DTO.RoleRES(
                R.id,
                R.roleName
            )from Role R
            """)
    List<RoleRES> findAllRole();
}
