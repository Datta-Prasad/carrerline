package com.klef.ms.sdp.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.klef.ms.sdp.dto.AdminRegistrationRequest;
import com.klef.ms.sdp.dto.RegisterRequest;
import com.klef.ms.sdp.entity.AppUser;
import com.klef.ms.sdp.repository.AppUserRepository;
import com.klef.ms.sdp.security.JwtUtil;
import com.klef.ms.sdp.service.JobService;

@ExtendWith(MockitoExtension.class)
class JobControllerAdminRegistrationTest {

    @Mock
    private JobService service;

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private UserDetailsService userDetailsService;

    @InjectMocks
    private JobController controller;

    @Test
    void createsAdminWithEncodedPasswordAndAdminOnlyAuthorization() throws Exception {
        AdminRegistrationRequest request = new AdminRegistrationRequest();
        request.setUsername(" second-admin ");
        request.setPassword("secure-test-password");
        when(appUserRepository.findByUsername("second-admin")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("secure-test-password")).thenReturn("bcrypt-hash");
        when(appUserRepository.save(any(AppUser.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<?> response = controller.registerAdmin(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Map<?, ?> body = assertInstanceOf(Map.class, response.getBody());
        assertEquals("second-admin", body.get("username"));
        assertEquals("ADMIN", body.get("role"));

        ArgumentCaptor<AppUser> userCaptor = ArgumentCaptor.forClass(AppUser.class);
        verify(appUserRepository).save(userCaptor.capture());
        assertEquals("second-admin", userCaptor.getValue().getUsername());
        assertEquals("ADMIN", userCaptor.getValue().getRole());
        assertEquals("bcrypt-hash", userCaptor.getValue().getPassword());

        PreAuthorize authorization = JobController.class
                .getMethod("registerAdmin", AdminRegistrationRequest.class)
                .getAnnotation(PreAuthorize.class);
        assertEquals("hasRole('ADMIN')", authorization.value());
    }

    @Test
    void rejectsDuplicateAdminUsername() {
        AdminRegistrationRequest request = new AdminRegistrationRequest();
        request.setUsername("existing-admin");
        request.setPassword("secure-test-password");
        when(appUserRepository.findByUsername("existing-admin"))
                .thenReturn(Optional.of(AppUser.builder().username("existing-admin").role("ADMIN").build()));

        ResponseEntity<?> response = controller.registerAdmin(request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        verify(appUserRepository, never()).save(any(AppUser.class));
    }

    @Test
    void publicRegistrationStillRejectsAdminRole() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("public-admin");
        request.setPassword("secure-test-password");
        request.setRole("ADMIN");

        ResponseEntity<?> response = controller.register(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(appUserRepository, never()).save(any(AppUser.class));
    }
}
