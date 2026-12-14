package com.example.demo.data;

import com.example.demo.dto.UserDto;
import com.example.demo.model.CameraSettings;
import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.repository.CameraSettingsRepository;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.user.IUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RequiredArgsConstructor
@Component
@Slf4j
public class DataInitializer implements CommandLineRunner {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final IUserService userService;
    private final CameraSettingsRepository cameraSettingsRepository;


        @Override
        public void run(String... args) {
            // Define the default roles
            List<String> defaultRoles = List.of(
                    "USER", "ADMIN","ACTIVE","ADD","DELETE","UPDATE","ROLES","USERMANAGEMENT","REPORTS","SCALESETTINGS",
                    "CAMERASETTINGS","EXPORT"
            );

            for (String roleName : defaultRoles) {
                roleRepository.findByName(roleName)
                        .orElseGet(() -> {
                            Role role = new Role();
                            role.setName(roleName);
                            return roleRepository.save(role);
                        });
            }
            initializeAdminUser();
            initializeDefaultCamera();

        }
    private void initializeAdminUser() {
        String adminUsername = "admin";
        String adminPassword = "admin123"; // You might want to make this configurable

        // Check if admin user already exists
        Optional<User> existingAdmin = userRepository.findByUserName(adminUsername);

        if (existingAdmin.isEmpty()) {
            try {
                // Create admin user DTO
                UserDto adminDto = new UserDto();
                adminDto.setUserCompanyId("ADMIN001");
                adminDto.setFirstName("System");
                adminDto.setLastName("Administrator");
                adminDto.setUserName(adminUsername);
                adminDto.setPassword(adminPassword);
                adminDto.setActive(true);

                Set<Role> adminRoles = new HashSet<>();
                roleRepository.findByName("ADMIN").ifPresent(adminRoles::add);
                adminDto.setRoles(adminRoles);

                // Create admin user using the service
                UserDto createdAdmin = userService.AddUser(adminDto);
//                // Add ADMIN role to the user
//                userService.addRoleToUser(
//                        userRepository.findByUserName(adminUsername)
//                                .orElseThrow().getId(),
//                        "ADMIN"
//                );
                log.info("Admin user created successfully: " + adminUsername);

            } catch (Exception e) {
                log.info("Failed to create admin user: " + e.getMessage());
            }
        } else {
            log.info("Admin user already exists: " + adminUsername);
        }
    }
    private void initializeDefaultCamera() {
        final Long checkId = 1L;
        final String defaultIp = "10.200.101.29";
        final String defaultUsername = "admin";
        final String defaultPassword = "1234asdf";

        boolean idOneExists = cameraSettingsRepository.existsById(checkId);
        if (idOneExists) {
            log.info("CameraSettings with id=1 already exists — skipping initialization.");
            return;
        }

        // OPTIONAL SAFETY: check by IP to avoid duplicates if DB prevents explicit id insert
        boolean ipExists = cameraSettingsRepository.findByIp(defaultIp).isPresent();
        if (ipExists) {
            log.info("CameraSettings with ip=" + defaultIp + " already exists — skipping initialization.");
            return;
        }

        try {
            CameraSettings camera = new CameraSettings();
            camera.setIp(defaultIp);
            camera.setUsername(defaultUsername);
            camera.setPassword(defaultPassword);

            CameraSettings saved = cameraSettingsRepository.save(camera);
            log.info("Default camera settings created. id = " + saved.getId() + ", ip = " + saved.getIp());
        } catch (Exception e) {
            log.error("Failed to save CameraSettings with explicit id, trying save without id. Error: {}",e.getMessage());
            try {
                CameraSettings camera = new CameraSettings();
                camera.setIp(defaultIp);
                camera.setUsername(defaultUsername);
                camera.setPassword(defaultPassword);
                CameraSettings saved = cameraSettingsRepository.save(camera);
                log.info("Default camera settings created (auto-generated id). id = " + saved.getId() + ", ip = " + saved.getIp());
            } catch (Exception ex) {
                log.error("Failed to save camera settings: " + ex.getMessage());
            }
        }
    }
}
