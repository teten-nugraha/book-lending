package com.teten.demandlane.service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.teten.demandlane.service.repository.UserRepository;
import com.teten.demandlane.service.security.dto.LoginRequest;
import com.teten.demandlane.service.security.dto.RegistrationRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;
  @Autowired private UserRepository userRepository;

  @BeforeEach
  void setup() {
    // Ensure cleanup or setup if needed, though Transactional handles rollback
  }

  @Test
  void login_Success() throws Exception {
    // User "johndoe" is created by DataInitializer with password "password"
    LoginRequest loginRequest = new LoginRequest();
    loginRequest.setUsername("johndoe");
    loginRequest.setPassword("password");

    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true))
        .andExpect(jsonPath("$.data.token").exists());
  }

  @Test
  void login_Failure_WrongPassword() throws Exception {
    LoginRequest loginRequest = new LoginRequest();
    loginRequest.setUsername("johndoe");
    loginRequest.setPassword("wrongpassword");

    // Depending on security config, this might return 401 or 403 or custom error. 
    // Spring Security default for authentication failure is usually 401.
    // However, if the service throws an exception that is handled by ExceptionHandler, it might be different.
    // JwtTokenService.getLoginResponse calls AuthenticationManager.authenticate which throws BadCredentialsException.
    // LoginControllerAdvice usually handles this. Let's assume it returns 401 or similar.
    // If not handled, it might be 401.
    
    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
        .andExpect(status().isUnauthorized()); 
  }

  @Test
  void register_Success() throws Exception {
    RegistrationRequest req = new RegistrationRequest();
    req.setName("New User");
    req.setUsername("newuser");
    req.setPassword("password");
    req.setEmail("newuser@example.com");

    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.success").value(true))
        .andExpect(jsonPath("$.message").value("Registrasi berhasil"));
  }

  @Test
  void register_Failure_ExistingUsername() throws Exception {
    // "johndoe" already exists
    RegistrationRequest req = new RegistrationRequest();
    req.setName("Duplicate User");
    req.setUsername("johndoe");
    req.setPassword("password");
    req.setEmail("duplicate@example.com");

    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isBadRequest()); // UserService likely throws exception for duplicate
  }
}
