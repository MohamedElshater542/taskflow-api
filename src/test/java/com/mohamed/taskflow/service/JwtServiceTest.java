package com.mohamed.taskflow.service;

import com.mohamed.taskflow.entity.Role;
import com.mohamed.taskflow.entity.User;
import com.mohamed.taskflow.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class JwtServiceTest {

    private JwtService jwtService;
    private User testUser;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret",
                "test-secret-key-for-unit-tests-only-not-for-production-use-1234567890");
        ReflectionTestUtils.setField(jwtService, "expirationMs", 3600000L);

        testUser = User.builder()
                .id(1L)
                .fullName("Test User")
                .email("test@example.com")
                .password("hashed")
                .role(Role.USER)
                .build();
    }

    @Test
    void generatesTokenContainingCorrectUsername() {
        String token = jwtService.generateToken(testUser);
        assertThat(jwtService.extractUsername(token)).isEqualTo("test@example.com");
    }

    @Test
    void validatesTokenForMatchingUser() {
        String token = jwtService.generateToken(testUser);
        assertThat(jwtService.isTokenValid(token, testUser)).isTrue();
    }

    @Test
    void rejectsTokenForDifferentUser() {
        String token = jwtService.generateToken(testUser);

        User otherUser = User.builder()
                .id(2L)
                .fullName("Other User")
                .email("other@example.com")
                .password("hashed")
                .role(Role.USER)
                .build();

        assertThat(jwtService.isTokenValid(token, otherUser)).isFalse();
    }
}
