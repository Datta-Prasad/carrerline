package com.klef.ms.sdp.service;

import java.util.List;

import com.klef.ms.sdp.dto.ProfileRequest;
import com.klef.ms.sdp.dto.ProfileResponse;

public interface ProfileService {
ProfileResponse addprofile(ProfileRequest request);
ProfileResponse updateprofile(ProfileRequest profile,long id);
List<ProfileResponse>display();
List<ProfileResponse> displayByprofileid(long id);
List<ProfileResponse> displayByUserId(long userId);
void deleteprofile(long id);
List<ProfileResponse> displayByloation(String location);
List<ProfileResponse> displayByskill(String skill);
List<ProfileResponse> profiletype(String profileType);

}
