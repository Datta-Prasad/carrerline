package com.klef.ms.sdp.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.klef.ms.sdp.configuration.FeignClientConfig;
import com.klef.ms.sdp.dto.ProfileResponse;

@FeignClient(name = "ProfileService", configuration = FeignClientConfig.class)
public interface ProfileClient {

    @GetMapping("/profile/displayallprofile")
    public List<ProfileResponse> displayallprofile();

    @GetMapping("/profile/displaybyid/{id}")
    public List<ProfileResponse> displaybyid(@PathVariable("id") long id);

    @GetMapping("/profile/skill/{skill}")
    public List<ProfileResponse> displaybyskill(@PathVariable("skill") String skill);
}
