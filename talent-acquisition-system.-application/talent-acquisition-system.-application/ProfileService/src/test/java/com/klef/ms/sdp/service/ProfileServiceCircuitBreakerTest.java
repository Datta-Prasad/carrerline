package com.klef.ms.sdp.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.klef.ms.sdp.ProfileServiceApplication;
import com.klef.ms.sdp.repository.ProfileRepository;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;

@SpringBootTest(
        classes = ProfileServiceApplication.class,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:profile-circuit-breaker",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=none",
                "eureka.client.enabled=false",
                "spring.cloud.discovery.enabled=false",
                "resilience4j.circuitbreaker.instances.profileService.sliding-window-size=2",
                "resilience4j.circuitbreaker.instances.profileService.minimum-number-of-calls=2",
                "resilience4j.circuitbreaker.instances.profileService.failure-rate-threshold=100",
                "resilience4j.circuitbreaker.instances.profileService.wait-duration-in-open-state=1m"
        })
class ProfileServiceCircuitBreakerTest {

    @Autowired
    private ProfileService profileService;

    @MockitoBean
    private ProfileRepository profileRepository;

    @Test
    void opensAfterRepeatedRepositoryFailures() {
        when(profileRepository.findByUserId(100L))
                .thenThrow(new IllegalStateException("database unavailable"));

        assertThrows(IllegalStateException.class, () -> profileService.displayByUserId(100L));
        assertThrows(IllegalStateException.class, () -> profileService.displayByUserId(100L));
        assertThrows(CallNotPermittedException.class, () -> profileService.displayByUserId(100L));

        verify(profileRepository, times(2)).findByUserId(100L);
    }
}
