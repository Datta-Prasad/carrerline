package com.klef.ms.sdp.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.klef.ms.sdp.config.JobFeignConfiguration;
import com.klef.ms.sdp.dto.ProfileResponse;

@FeignClient(name = "ProfileService", configuration = JobFeignConfiguration.class)
public interface ProfileClient {

    @GetMapping("/profile/displayallprofile")
    List<ProfileResponse> getAllProfiles();

    @GetMapping("/profile/displaybyuserid/{userId}")
    List<ProfileResponse> getProfilesByUserId(@PathVariable("userId") Long userId);
}
