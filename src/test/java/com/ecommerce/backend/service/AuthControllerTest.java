package com.ecommerce.backend.service;

import com.ecommerce.backend.controller.AuthController;
import com.ecommerce.backend.dto.LoginRequest;
import com.ecommerce.backend.service.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthController authController;

    @Test
    void testLogin() {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("test@gmail.com");
        loginRequest.setPassword("123456");

        when(userService.login(loginRequest)).thenReturn("mock-jwt-token");

        // Act
        String token = authController.login(loginRequest);

        // Assert
        assertNotNull(token);
        assertEquals("mock-jwt-token", token);
    }
}