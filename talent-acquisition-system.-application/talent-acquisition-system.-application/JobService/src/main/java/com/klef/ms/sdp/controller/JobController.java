package com.klef.ms.sdp.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.JobRequest;
import com.klef.ms.sdp.dto.JobResponse;
import com.klef.ms.sdp.dto.AdminRegistrationRequest;
import com.klef.ms.sdp.dto.LoginRequest;
import com.klef.ms.sdp.dto.LoginResponse;
import com.klef.ms.sdp.dto.ProfileResponse;
import com.klef.ms.sdp.dto.RegisterRequest;
import com.klef.ms.sdp.entity.AppUser;
import com.klef.ms.sdp.repository.AppUserRepository;
import com.klef.ms.sdp.security.JwtUtil;
import com.klef.ms.sdp.service.JobService;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/jobs")
public class JobController {

    private static final Set<String> ALLOWED_ROLES = Set.of("JOB_SEEKER", "RECRUITER");

    @Autowired
    private JobService service;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private org.springframework.security.core.userdetails.UserDetailsService userDetailsService;

    @GetMapping("/")
    public String home() {
        return "Job Service Project";
    }

    @PostMapping({"/register", "/auth/register"})
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();

        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username and password are required"));
        }

        String role;
        try {
            role = normalizeRole(request.getRole());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }

        if (appUserRepository.findByUsername(username.trim()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Username already exists"));
        }

        AppUser user = AppUser.builder()
                .username(username.trim())
                .password(passwordEncoder.encode(password))
                .role(role)
                .enabled(true)
                .build();

        AppUser savedUser = appUserRepository.save(user);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "User registered successfully");
        response.put("userId", savedUser.getId());
        response.put("username", savedUser.getUsername());
        response.put("role", savedUser.getRole());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admins")
    public ResponseEntity<?> registerAdmin(@Valid @RequestBody AdminRegistrationRequest request) {
        String username = request.getUsername().trim();
        if (appUserRepository.findByUsername(username).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Username already exists"));
        }

        AppUser admin = AppUser.builder()
                .username(username)
                .password(passwordEncoder.encode(request.getPassword()))
                .role("ADMIN")
                .enabled(true)
                .build();
        AppUser savedAdmin = appUserRepository.save(admin);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Administrator registered successfully");
        response.put("userId", savedAdmin.getId());
        response.put("username", savedAdmin.getUsername());
        response.put("role", savedAdmin.getRole());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    private String normalizeRole(String role) {
        String normalized = (role == null ? "JOB_SEEKER" : role.trim());
        if (normalized.isEmpty()) {
            normalized = "JOB_SEEKER";
        }

        normalized = normalized.replace('-', '_').toUpperCase(Locale.ROOT);
        if (normalized.startsWith("ROLE_")) {
            normalized = normalized.substring(5);
        }
        if ("JOBSEEKER".equals(normalized) || "CANDIDATE".equals(normalized)) {
            normalized = "JOB_SEEKER";
        }
        if ("RECURITER".equals(normalized)) {
            normalized = "RECRUITER";
        }

        if (!ALLOWED_ROLES.contains(normalized)) {
            throw new IllegalArgumentException("Role must be one of: JOB_SEEKER, RECRUITER");
        }

        return normalized;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        if (request.getUsername() == null || request.getPassword() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Username and password are required"));
        }

        AppUser user = appUserRepository.findByUsername(request.getUsername().trim())
                .orElse(null);

        if (user == null
                || !user.isEnabled()
                || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid username or password"));
        }

        org.springframework.security.core.userdetails.UserDetails userDetails =
                userDetailsService.loadUserByUsername(user.getUsername());
        String token = jwtUtil.generateToken(userDetails, user.getId());

        return ResponseEntity.ok(new LoginResponse(token, user.getUsername(), user.getRole(), user.getId()));
    }

    @Hidden
    @PostMapping("/auth/login")
    public ResponseEntity<?> loginAlias(@Valid @RequestBody LoginRequest request) {
        return login(request);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @PostMapping("/add")
    public ResponseEntity<JobResponse> addjob(@Valid @RequestBody JobRequest request) {
        return ResponseEntity.ok(service.addjob(request));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','JOB_SEEKER')")
    @GetMapping("/displayall")
    public ResponseEntity<List<JobResponse>> getalljob() {
        return ResponseEntity.ok(service.getalljob());
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','JOB_SEEKER')")
    @GetMapping("/display/{id}")
    public ResponseEntity<JobResponse> getById(@PathVariable long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @PutMapping("/update/{id}")
    public ResponseEntity<JobResponse> updatejob(
            @PathVariable long id,
            @Valid @RequestBody JobRequest request) {
        return ResponseEntity.ok(service.updatejob(id, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deletejob(@PathVariable long id) {
        return ResponseEntity.ok(service.deletejob(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','JOB_SEEKER')")
    @GetMapping("/recruiter/{recruiterId}")
    public ResponseEntity<List<JobResponse>> Recruiterjob(@PathVariable long recruiterId) {
        return ResponseEntity.ok(service.Recruiterjob(recruiterId));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','JOB_SEEKER')")
    @GetMapping("/location/{location}")
    public ResponseEntity<List<JobResponse>> getByLocation(@PathVariable String location) {
        return ResponseEntity.ok(service.getByLocation(location));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','JOB_SEEKER')")
    @GetMapping("/title/{title}")
    public ResponseEntity<List<JobResponse>> getByTitle(@PathVariable String title) {
        return ResponseEntity.ok(service.getByTilte(title));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','JOB_SEEKER')")
    @GetMapping("/skill/{skill}")
    public ResponseEntity<List<JobResponse>> getByskill(@PathVariable String skill) {
        return ResponseEntity.ok(service.getByskill(skill));
    }

    // Inter-service client communication to Profile Service
    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @GetMapping("/displayallprofiles")
    public ResponseEntity<List<ProfileResponse>> getAllProfiles() {
        return ResponseEntity.ok(service.displayallprofile());
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @GetMapping("/displayprofilebyskill/{skill}")
    public ResponseEntity<List<ProfileResponse>> getbyskill(@PathVariable String skill) {
        return ResponseEntity.ok(service.displaybyskill(skill));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @GetMapping("/displaybyprofileid/{id}")
    public ResponseEntity<List<ProfileResponse>> displaybyid(@PathVariable long id) {
        return ResponseEntity.ok(service.displaybyid(id));
    }
}
