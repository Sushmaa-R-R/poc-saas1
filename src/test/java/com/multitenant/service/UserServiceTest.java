package com.multitenant.service;

import com.multitenant.dto.UserDTO;
import com.multitenant.entity.User;
import com.multitenant.entity.UserRole;
import com.multitenant.exception.ForbiddenAccessException;
import com.multitenant.exception.UserNotFoundException;
import com.multitenant.repository.UserRepository;
import com.multitenant.security.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private UserDTO userDTO;
    private User user;
    private CustomUserDetails customUserDetails;

    @BeforeEach
    void setUp() {
        userDTO = UserDTO.builder()
                .email("user@test.com")
                .firstName("John")
                .lastName("Doe")
                .build();

        user = User.builder()
                .id(1L)
                .email("user@test.com")
                .firstName("John")
                .lastName("Doe")
                .password("encodedPassword")
                .role(UserRole.STANDARD_USER)
                .build();

        customUserDetails = CustomUserDetails.builder()
                .id(1L)
                .email("admin@test.com")
                .role("TENANT_ADMIN")
                .tenantId(1L)
                .tenantIdentifier("test")
                .build();
    }

    @Test
    void testGetUserById_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        setupSecurityContext(customUserDetails);

        UserDTO result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals("user@test.com", result.getEmail());
    }

    @Test
    void testGetUserById_NotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        setupSecurityContext(customUserDetails);

        assertThrows(UserNotFoundException.class, () ->
                userService.getUserById(1L));
    }

    @Test
    void testGetUserById_ForbiddenAccess() {
        CustomUserDetails otherUser = CustomUserDetails.builder()
                .id(2L)
                .email("other@test.com")
                .role("STANDARD_USER")
                .tenantId(1L)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        setupSecurityContext(otherUser);

        assertThrows(ForbiddenAccessException.class, () ->
                userService.getUserById(1L));
    }

    @Test
    void testGetUserByEmail_Success() {
        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));

        UserDTO result = userService.getUserByEmail("user@test.com");

        assertNotNull(result);
        assertEquals("user@test.com", result.getEmail());
    }

    @Test
    void testGetUserByEmail_NotFound() {
        when(userRepository.findByEmail("notfound@test.com")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () ->
                userService.getUserByEmail("notfound@test.com"));
    }

    private void setupSecurityContext(CustomUserDetails userDetails) {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        SecurityContextHolder.setContext(securityContext);
    }
}
