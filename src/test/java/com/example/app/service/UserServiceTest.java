package com.example.app.service;

import com.example.app.entity.Role;
import com.example.app.repository.RoleRepository;
import com.example.app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        userService = new UserService(userRepository, roleRepository, passwordEncoder);
    }

    @Test
    void constructor_ShouldCreateInstance() {
        assertNotNull(userService);
    }

    @Test
    void delete_WhenUserNotFound_ShouldThrowException() {
        when(userRepository.existsById(99L)).thenReturn(false);
        assertThrows(com.example.app.exception.ResourceNotFoundException.class,
                () -> userService.delete(99L));
    }

    @Test
    void passwordEncoder_ShouldEncodeAndMatch() {
        String rawPassword = "test123";
        String encoded = passwordEncoder.encode(rawPassword);
        assertTrue(passwordEncoder.matches(rawPassword, encoded));
    }
}
