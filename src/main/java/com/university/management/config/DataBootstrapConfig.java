package com.university.management.config;

import com.university.management.entity.Role;
import com.university.management.entity.User;
import com.university.management.enums.AccountStatus;
import com.university.management.enums.RoleType;
import com.university.management.repository.RoleRepository;
import com.university.management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataBootstrapConfig implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.super-admin.email:superadmin@university.edu}")
    private String superAdminEmail;

    @Value("${app.bootstrap.super-admin.password:SuperAdmin@123}")
    private String superAdminPassword;

    @Value("${app.bootstrap.super-admin.name:System Super Admin}")
    private String superAdminName;

    @Override
    @Transactional
    public void run(String... args) {
        for (RoleType roleType : RoleType.values()) {
            roleRepository.findByName(roleType).orElseGet(() ->
                    roleRepository.save(Role.builder()
                            .name(roleType)
                            .description(roleType.name() + " role")
                            .build()));
        }

        if (!userRepository.existsByRole_NameAndDeletedFalse(RoleType.SUPER_ADMIN)
                && !userRepository.existsByEmailIgnoreCase(superAdminEmail)) {
            Role superAdminRole = roleRepository.findByName(RoleType.SUPER_ADMIN).orElseThrow();
            User superAdmin = User.builder()
                    .fullName(superAdminName)
                    .email(superAdminEmail.toLowerCase())
                    .password(passwordEncoder.encode(superAdminPassword))
                    .role(superAdminRole)
                    .status(AccountStatus.ACTIVE)
                    .build();
            userRepository.save(superAdmin);
            log.info("Bootstrapped default SUPER_ADMIN account: {}", superAdminEmail);
        }
    }
}
