package com.edusphere.controller;

import com.edusphere.dto.AuthResponse;
import com.edusphere.dto.LoginRequest;
import com.edusphere.dto.RegisterRequest;
import com.edusphere.dto.UserDto;
import com.edusphere.entity.Role;
import com.edusphere.exception.GlobalExceptionHandler;
import com.edusphere.security.CustomUserDetailsService;
import com.edusphere.security.JwtService;
import com.edusphere.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@org.springframework.context.annotation.Import(GlobalExceptionHandler.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    // Not exercised directly - just here so the JwtAuthenticationFilter bean (pulled in by
    // @WebMvcTest's component scan) can be constructed; addFilters=false keeps it out of the chain.
    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void registerReturnsCreatedWithTokenAndUser() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setName("Aisha Khan");
        request.setEmail("aisha@example.com");
        request.setPassword("password123");

        UserDto userDto = UserDto.builder().id(1L).name("Aisha Khan").email("aisha@example.com").role(Role.STUDENT).build();
        AuthResponse response = AuthResponse.builder().token("fake-jwt-token").user(userDto).build();
        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("fake-jwt-token"))
                .andExpect(jsonPath("$.user.email").value("aisha@example.com"));
    }

    @Test
    void registerRejectsInvalidPayloadWithBadRequest() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setName("");
        request.setEmail("not-an-email");
        request.setPassword("short");

        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginReturnsTokenOnValidCredentials() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("instructor1@edusphere.com");
        request.setPassword("Instructor@123");

        UserDto userDto = UserDto.builder().id(2L).name("Rachel Kim").email("instructor1@edusphere.com").role(Role.INSTRUCTOR).build();
        AuthResponse response = AuthResponse.builder().token("another-token").user(userDto).build();
        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role").value("INSTRUCTOR"));
    }
}
