package com.Company.SMS.Roles.Service;

import com.Company.SMS.Repository.RoleRepo;
import com.Company.SMS.Roles.DTO.RoleRES;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleService {

    @Autowired
    private RoleRepo roleRepo;


    public List<RoleRES> getAllRoles() {
        return roleRepo.findAllRole();
    }

}
