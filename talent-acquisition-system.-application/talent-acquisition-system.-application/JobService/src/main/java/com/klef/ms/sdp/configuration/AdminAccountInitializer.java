package com.klef.ms.sdp.configuration;

import java.util.Locale;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.klef.ms.sdp.entity.AppUser;
import com.klef.ms.sdp.repository.AppUserRepository;

@Component
public class AdminAccountInitializer implements ApplicationRunner {

    private static final Logger LOGGER = Logger.getLogger(AdminAccountInitializer.class.getName());

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    public AdminAccountInitializer(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap-admin.username:}") String username,
            @Value("${app.bootstrap-admin.password:}") String password) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        boolean hasUsername = StringUtils.hasText(username);
        boolean hasPassword = StringUtils.hasText(password);

        if (!hasUsername && !hasPassword) {
            return;
        }
        if (!hasUsername || !hasPassword) {
            throw new IllegalStateException(
                    "Both ADMIN_USERNAME and ADMIN_PASSWORD must be configured to bootstrap an administrator");
        }

        String normalizedUsername = username.trim();
        appUserRepository.findByUsername(normalizedUsername).ifPresentOrElse(
                existingUser -> {
                    String existingRole = existingUser.getRole();
                    if (existingRole != null && existingRole.startsWith("ROLE_")) {
                        existingRole = existingRole.substring(5);
                    }
                    if (!"ADMIN".equalsIgnoreCase(existingRole)) {
                        throw new IllegalStateException(
                                "The configured administrator username already belongs to a non-admin account");
                    }
                    LOGGER.info("Configured administrator already exists; skipping bootstrap creation");
                },
                () -> {
                    AppUser admin = AppUser.builder()
                            .username(normalizedUsername)
                            .password(passwordEncoder.encode(password))
                            .role("ADMIN")
                            .enabled(true)
                            .build();
                    appUserRepository.save(admin);
                    LOGGER.info("Created administrator account from bootstrap configuration");
                });
    }
}
