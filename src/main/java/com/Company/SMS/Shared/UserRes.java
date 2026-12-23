package com.Company.SMS.Shared;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRes {
    private Long id;
    private String firstName;
    private String email;
    private String password;
    private String role;
    private Boolean isDeleted;

}
