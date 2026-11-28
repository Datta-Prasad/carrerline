package com.klef.ms.sdp.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klef.ms.sdp.dto.ProfileRequest;
import com.klef.ms.sdp.dto.ProfileResponse;
import com.klef.ms.sdp.entity.Profile;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.ProfileRepository;

@ExtendWith(MockitoExtension.class)
class ProfileServiceImplTest {

    @Mock
    private ProfileRepository profileRepository;

    @InjectMocks
    private ProfileServiceImpl profileService;

    private Profile sampleProfile;
    private ProfileRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleProfile = Profile.builder()
                .id(1L)
                .userId(100L)
                .firstName("Sai")
                .lastName("Sathwik")
                .email("sathwik@example.com")
                .phone("9876543210")
                .location("Hyderabad")
                .bio("Java Developer")
                .skills("Java, Spring Boot, Microservices")
                .profileType("JOB_SEEKER")
                .build();

        sampleRequest = new ProfileRequest();
        sampleRequest.setUserid(100L);
        sampleRequest.setFirstName("Sai");
        sampleRequest.setLastName("Sathwik");
        sampleRequest.setEmail("sathwik@example.com");
        sampleRequest.setPhone("9876543210");
        sampleRequest.setLocation("Hyderabad");
        sampleRequest.setBio("Java Developer");
        sampleRequest.setSkills("Java, Spring Boot, Microservices");
        sampleRequest.setProfileType("JOB_SEEKER");
    }

    @Test
    void testAddProfile() {
        when(profileRepository.save(any(Profile.class))).thenReturn(sampleProfile);

        ProfileResponse response = profileService.addprofile(sampleRequest);

        assertNotNull(response);
        assertEquals(100L, response.getUserId());
        assertEquals("Sai", response.getFirstName());
        verify(profileRepository, times(1)).save(any(Profile.class));
    }

    @Test
    void testDisplayAllProfiles() {
        when(profileRepository.findAll()).thenReturn(List.of(sampleProfile));

        List<ProfileResponse> responses = profileService.display();

        assertFalse(responses.isEmpty());
        assertEquals(1, responses.size());
    }

    @Test
    void testDisplayByUserId() {
        when(profileRepository.findByUserId(100L)).thenReturn(List.of(sampleProfile));

        List<ProfileResponse> responses = profileService.displayByUserId(100L);

        assertFalse(responses.isEmpty());
        assertEquals(1, responses.size());
        assertEquals("Sai", responses.get(0).getFirstName());
    }

    @Test
    void testDeleteProfile_Success() {
        when(profileRepository.existsById(1L)).thenReturn(true);
        doNothing().when(profileRepository).deleteById(1L);

        assertDoesNotThrow(() -> profileService.deleteprofile(1L));
        verify(profileRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteProfile_NotFound() {
        when(profileRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> profileService.deleteprofile(99L));
    }
}
