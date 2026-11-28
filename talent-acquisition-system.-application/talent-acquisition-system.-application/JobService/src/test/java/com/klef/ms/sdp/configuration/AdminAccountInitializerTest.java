package com.klef.ms.sdp.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.klef.ms.sdp.entity.AppUser;
import com.klef.ms.sdp.repository.AppUserRepository;

@ExtendWith(MockitoExtension.class)
class AdminAccountInitializerTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void createsAdminWithEncodedPasswordWhenConfigured() throws Exception {
        AdminAccountInitializer initializer = new AdminAccountInitializer(
                appUserRepository, passwordEncoder, " admin ", "secure-test-password");
        when(appUserRepository.findByUsername("admin")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("secure-test-password")).thenReturn("bcrypt-hash");

        initializer.run(new DefaultApplicationArguments());

        ArgumentCaptor<AppUser> userCaptor = ArgumentCaptor.forClass(AppUser.class);
        verify(appUserRepository).save(userCaptor.capture());
        assertEquals("admin", userCaptor.getValue().getUsername());
        assertEquals("ADMIN", userCaptor.getValue().getRole());
        assertEquals("bcrypt-hash", userCaptor.getValue().getPassword());
    }

    @Test
    void doesNotCreateAdminWhenCredentialsAreNotConfigured() throws Exception {
        AdminAccountInitializer initializer = new AdminAccountInitializer(
                appUserRepository, passwordEncoder, "", "");

        initializer.run(new DefaultApplicationArguments());

        verify(appUserRepository, never()).save(any(AppUser.class));
    }

    @Test
    void rejectsPartialAdminCredentials() {
        AdminAccountInitializer initializer = new AdminAccountInitializer(
                appUserRepository, passwordEncoder, "admin", "");

        assertThrows(
                IllegalStateException.class,
                () -> initializer.run(new DefaultApplicationArguments()));
    }

    @Test
    void refusesToPromoteAnExistingNonAdminAccount() {
        AdminAccountInitializer initializer = new AdminAccountInitializer(
                appUserRepository, passwordEncoder, "admin", "secure-test-password");
        when(appUserRepository.findByUsername("admin"))
                .thenReturn(Optional.of(AppUser.builder().username("admin").role("RECRUITER").build()));

        assertThrows(
                IllegalStateException.class,
                () -> initializer.run(new DefaultApplicationArguments()));
        verify(appUserRepository, never()).save(any(AppUser.class));
    }
}
