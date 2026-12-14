package com.example.demo.dto;

import com.example.demo.model.Role;
import lombok.Data;

import java.util.Set;

@Data
public class UserDto {
    private String userCompanyId;
    private String firstName;
    private String lastName;
    private String userName;
    private String password;
    private Set<Role> roles;
    private boolean active;
}
