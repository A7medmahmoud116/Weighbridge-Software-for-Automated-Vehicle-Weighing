package com.example.demo.service.user;

import com.example.demo.dto.UserDto;
import com.example.demo.request.LoginRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

public interface IUserService {
    UserDto AddUser(UserDto user);

    String login(LoginRequest loginRequest);

    UserDto getUser(String username);

    UserDto getUserById(Long id);

    List<UserDto> getAllUsers();

    UserDto updateUser(Long id, UserDto user);

    void deleteUser(Long id);

    // Role management methods
    UserDto addRoleToUser(Long userId, String roleName);

    UserDto removeRoleFromUser(Long userId, String roleName);

    Set<String> getUserRoles(Long userId);

    @Transactional
    void deactivateUser(Long id);

    @Transactional
    void activateUser(Long id);

    List<UserDto> getAllActiveUsers();

    List<UserDto> getAllInactiveUsers();
}