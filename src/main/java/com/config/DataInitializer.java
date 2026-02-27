package com.config;

import com.entity.Permission;
import com.entity.Role;
import com.entity.User;
import com.entity.UserRole;
import com.repository.RoleRepository;
import com.repository.UserRepository;
import com.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

//@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        initializeRoles();
        initializeUsers();
    }

    private void initializeRoles() {
        if (roleRepository.findByName("USER").isEmpty()) {
            Role userRole = new Role();
            userRole.setName("USER");
            userRole.setDescription("Regular user with basic permissions");
            userRole.setPermissions(new HashSet<>(EnumSet.of(
                    Permission.SERVER_READ,
                    Permission.CHANNEL_READ,
                    Permission.MESSAGE_READ,
                    Permission.MESSAGE_CREATE
            )));
            roleRepository.save(userRole);
            log.info("Created USER role");
        }

        if (roleRepository.findByName("MODERATOR").isEmpty()) {
            Role moderatorRole = new Role();
            moderatorRole.setName("MODERATOR");
            moderatorRole.setDescription("Moderator with enhanced permissions");
            moderatorRole.setPermissions(new HashSet<>(EnumSet.of(
                    Permission.SERVER_READ,
                    Permission.SERVER_CREATE,
                    Permission.SERVER_UPDATE,
                    Permission.SERVER_MANAGE_MEMBERS,
                    Permission.CHANNEL_READ,
                    Permission.CHANNEL_CREATE,
                    Permission.CHANNEL_UPDATE,
                    Permission.MESSAGE_READ,
                    Permission.MESSAGE_CREATE,
                    Permission.MESSAGE_UPDATE,
                    Permission.MESSAGE_DELETE
            )));
            roleRepository.save(moderatorRole);
            log.info("Created MODERATOR role");
        }

        if (roleRepository.findByName("ADMIN").isEmpty()) {
            Role adminRole = new Role();
            adminRole.setName("ADMIN");
            adminRole.setDescription("Administrator with full permissions");
            adminRole.setPermissions(new HashSet<>(EnumSet.of(
                    Permission.SERVER_READ,
                    Permission.SERVER_CREATE,
                    Permission.SERVER_UPDATE,
                    Permission.SERVER_DELETE,
                    Permission.SERVER_MANAGE_MEMBERS,
                    Permission.CHANNEL_READ,
                    Permission.CHANNEL_CREATE,
                    Permission.CHANNEL_UPDATE,
                    Permission.CHANNEL_DELETE,
                    Permission.MESSAGE_READ,
                    Permission.MESSAGE_CREATE,
                    Permission.MESSAGE_UPDATE,
                    Permission.MESSAGE_DELETE,
                    Permission.USER_READ,
                    Permission.USER_UPDATE,
                    Permission.ADMIN_READ,
                    Permission.ADMIN_CREATE,
                    Permission.ADMIN_UPDATE
            )));
            roleRepository.save(adminRole);
            log.info("Created ADMIN role");
        }

        if (roleRepository.findByName("SUPER_ADMIN").isEmpty()) {
            Role superAdminRole = new Role();
            superAdminRole.setName("SUPER_ADMIN");
            superAdminRole.setDescription("Super Administrator with all permissions");
            superAdminRole.setPermissions(new HashSet<>(EnumSet.allOf(Permission.class)));
            roleRepository.save(superAdminRole);
            log.info("Created SUPER_ADMIN role");
        }
    }

    private void initializeUsers() {
        if (userRepository.findByEmail("user@example.com").isEmpty()) {
            User user = new User();
            user.setEmail("user@example.com");
            user.setPassword(passwordEncoder.encode("password"));
            user.setDisplayName("John Doe");
            user.setEnabled(true);
            user.setVerified(true);
            userRepository.save(user);

            Role userRole = roleRepository.findByName("USER").orElseThrow();
            UserRole userUserRole = new UserRole();
            userUserRole.setUser(user);
            userUserRole.setRole(userRole);
            userRoleRepository.save(userUserRole);
            log.info("Created test user: user@example.com");
        }

        if (userRepository.findByEmail("admin@example.com").isEmpty()) {
            User admin = new User();
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode("password"));
            admin.setDisplayName("Admin User");
            admin.setEnabled(true);
            admin.setVerified(true);
            userRepository.save(admin);

            Role adminRole = roleRepository.findByName("ADMIN").orElseThrow();
            UserRole adminUserRole = new UserRole();
            adminUserRole.setUser(admin);
            adminUserRole.setRole(adminRole);
            userRoleRepository.save(adminUserRole);
            log.info("Created test admin: admin@example.com");
        }

        if (userRepository.findByEmail("superadmin@example.com").isEmpty()) {
            User superAdmin = new User();
            superAdmin.setEmail("superadmin@example.com");
            superAdmin.setPassword(passwordEncoder.encode("password"));
            superAdmin.setDisplayName("Super Admin");
            superAdmin.setEnabled(true);
            superAdmin.setVerified(true);
            userRepository.save(superAdmin);

            Role superAdminRole = roleRepository.findByName("SUPER_ADMIN").orElseThrow();
            UserRole superAdminUserRole = new UserRole();
            superAdminUserRole.setUser(superAdmin);
            superAdminUserRole.setRole(superAdminRole);
            userRoleRepository.save(superAdminUserRole);
            log.info("Created test super admin: superadmin@example.com");
        }
    }
}