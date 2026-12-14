package com.example.demo.service.user;

import com.example.demo.dto.UserDto;
import com.example.demo.exceptions.AlreadyExistsException;
import com.example.demo.exceptions.ResourceNotFoundException;
import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.request.LoginRequest;
import com.example.demo.security.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final ModelMapper modelMapper;
    private final RoleRepository roleRepository;

    // Helper method
    private UserDto mapToDto(User entity) {
        UserDto dto = new UserDto();
        dto.setUserCompanyId(entity.getUserCompanyId());
        dto.setFirstName(entity.getFirstName());
        dto.setLastName(entity.getLastName());
        dto.setUserName(entity.getUsername());
        dto.setActive(entity.isActive());
        return dto;
    }

    @Override
    @Transactional
    public UserDto AddUser(UserDto userDto) {
        // Check if username already exists
        if (userRepository.findByUserName(userDto.getUserName()).isPresent()) {
            throw new AlreadyExistsException("Username already exists: " + userDto.getUserName());
        }

        // Create new user manually
        User newUser = new User();
        newUser.setUserCompanyId(userDto.getUserCompanyId());
        newUser.setFirstName(userDto.getFirstName());
        newUser.setLastName(userDto.getLastName());
        newUser.setUserName(userDto.getUserName());
        newUser.setPassword(passwordEncoder.encode(userDto.getPassword()));
        newUser.setActive(true);


        Set<Role> roles = new HashSet<>();

        if (userDto.getRoles() != null && !userDto.getRoles().isEmpty()) {
            // Validate and fetch all roles from database
            for (Role role : userDto.getRoles()) {
                Role existingRole = roleRepository.findByName(role.getName())
                        .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + role.getName()));
                roles.add(existingRole);
            }
        } else {
            // If no roles provided, throw exception (or set default USER role if you prefer)
            throw new ResourceNotFoundException("At least one role must be provided for the user");
        }

        newUser.setRoles(roles);
//        // Default role = USER
//        Role defaultRole = roleRepository.findByName("USER")
//                .orElseGet(() -> {
//                    Role role = new Role();
//                    role.setName("USER");
//                    return roleRepository.save(role);
//                });

        //newUser.setRoles(Set.of(defaultRole));

        User savedUser = userRepository.save(newUser);

        return mapToDto(savedUser);
    }

    @Override
    public String login(LoginRequest loginRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUserName(),
                            loginRequest.getPassword()
                    )
            );
        } catch (Exception ex) {
            throw new BadCredentialsException("Invalid username or password");
        }

        return jwtUtil.generateToken(loginRequest.getUserName());
    }

    @Override
    public UserDto getUser(String username) {
        User entity = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
        return mapToDto(entity);
    }

    @Override
    public UserDto getUserById(Long id) {
        User entity = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return mapToDto(entity);
    }

    @Override
    public List<UserDto> getAllUsers() {
        List<User> entities = userRepository.findAll();
        return entities.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserDto updateUser(Long id, UserDto userDto) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        // Check if new username is already taken by another user
        if (userDto.getUserName() != null && !userDto.getUserName().equals(existingUser.getUsername())) {
            if (userRepository.findByUserName(userDto.getUserName()).isPresent()) {
                throw new AlreadyExistsException("Username already exists: " + userDto.getUserName());
            }
        }

        // Update fields
        if (userDto.getUserCompanyId() != null) existingUser.setUserCompanyId(userDto.getUserCompanyId());
        if (userDto.getFirstName() != null) existingUser.setFirstName(userDto.getFirstName());
        if (userDto.getLastName() != null) existingUser.setLastName(userDto.getLastName());
        if (userDto.getUserName() != null) existingUser.setUserName(userDto.getUserName());
        if (userDto.getPassword() != null && !userDto.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(userDto.getPassword()));
        }
        existingUser.setActive(userDto.isActive());

        User updatedUser = userRepository.save(existingUser);

        return mapToDto(updatedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        userRepository.delete(existingUser);
    }

    @Override
    @Transactional
    public UserDto addRoleToUser(Long userId, String roleName) {
        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));

        existingUser.getRoles().add(role);
        User updatedUser = userRepository.save(existingUser);

        return mapToDto(updatedUser);
    }

    @Override
    @Transactional
    public UserDto removeRoleFromUser(Long userId, String roleName) {
        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));

        existingUser.getRoles().remove(role);
        User updatedUser = userRepository.save(existingUser);

        return mapToDto(updatedUser);
    }

    @Override
    public Set<String> getUserRoles(Long userId) {
        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        return existingUser.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
    }

    @Override
    @Transactional
    public void deactivateUser(Long id) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        existingUser.setActive(false);
        userRepository.save(existingUser);
    }


    @Override
    @Transactional
    public void activateUser(Long id) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        existingUser.setActive(true);
        userRepository.save(existingUser);
    }

    @Override
    public List<UserDto> getAllActiveUsers() {
        return userRepository.findByActiveTrue()
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    @Override
    public List<UserDto> getAllInactiveUsers() {
        return userRepository.findByActiveFalse()
                .stream()
                .map(this::mapToDto)
                .toList();
    }
}