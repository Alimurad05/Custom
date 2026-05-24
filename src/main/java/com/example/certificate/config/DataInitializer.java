package com.example.certificate.config;

import com.example.certificate.entity.User;
import com.example.certificate.entity.UserRole;
import com.example.certificate.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        fixRoleCheckConstraint();
        migrateCertificatesTable();

        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@example.com")
                    .role(UserRole.ADMIN)
                    .build();
            userRepository.save(admin);
            System.out.println("Default admin user created: username=admin, password=admin123");
        }
    }

    private void migrateCertificatesTable() {
        jdbcTemplate.execute(
            "ALTER TABLE certificates ADD COLUMN IF NOT EXISTS verified boolean NOT NULL DEFAULT false"
        );
        jdbcTemplate.execute(
            "ALTER TABLE certificates ADD COLUMN IF NOT EXISTS verified_by_id bigint"
        );
        jdbcTemplate.execute(
            "ALTER TABLE certificates ADD COLUMN IF NOT EXISTS verified_at timestamp"
        );
    }

    private void fixRoleCheckConstraint() {
        jdbcTemplate.execute("ALTER TABLE users DROP CONSTRAINT IF EXISTS users_role_check");
        jdbcTemplate.execute(
                "ALTER TABLE users ADD CONSTRAINT users_role_check " +
                "CHECK (role IN ('ADMIN', 'EXPORTER', 'REVIEWER', 'CUSTOMS'))"
        );
    }
}
