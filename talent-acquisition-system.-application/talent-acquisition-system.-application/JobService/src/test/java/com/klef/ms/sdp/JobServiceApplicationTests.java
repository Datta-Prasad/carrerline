package com.klef.ms.sdp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "jwt.secret=careerlink-test-only-secret-at-least-32-bytes-long")
class JobServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}
