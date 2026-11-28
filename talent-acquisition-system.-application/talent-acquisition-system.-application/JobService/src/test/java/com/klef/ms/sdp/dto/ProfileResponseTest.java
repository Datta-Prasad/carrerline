package com.klef.ms.sdp.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

class ProfileResponseTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void deserializesProfileServiceResponse() throws Exception {
        String json = """
                [{
                  "id": 3,
                  "userId": 4,
                  "firstName": "Alex",
                  "lastName": "Smith",
                  "profileType": "JOB_SEEKER"
                }]
                """;

        ProfileResponse[] profiles = objectMapper.readValue(json, ProfileResponse[].class);

        assertEquals(1, profiles.length);
        assertEquals(3L, profiles[0].getId());
        assertEquals(4L, profiles[0].getUserId());
        assertEquals("Alex", profiles[0].getFirstName());
        assertEquals("Smith", profiles[0].getLastName());
        assertEquals("JOB_SEEKER", profiles[0].getProfileType());
    }
}
