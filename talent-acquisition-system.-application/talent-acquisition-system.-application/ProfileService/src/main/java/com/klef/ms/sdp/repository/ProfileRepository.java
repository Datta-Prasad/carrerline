package com.klef.ms.sdp.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.ms.sdp.dto.ProfileResponse;
import com.klef.ms.sdp.entity.Profile;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, Long> {
    List<Profile> findBySkillsContaining(String skill);
    List<Profile> findByLocationContaining(String location);
    List<Profile> findByProfileType(String profileType);
    List<Profile> findByUserId(Long userId);
}
