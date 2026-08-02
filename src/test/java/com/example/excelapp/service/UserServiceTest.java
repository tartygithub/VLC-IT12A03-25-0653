package com.example.excelapp.service;

import com.example.excelapp.model.User;
import com.example.excelapp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User sampleUser;

    @BeforeEach
    public void setUp() {
        sampleUser = new User();
        sampleUser.setUsername("testuser");
        sampleUser.setPassword("plainPassword");
        sampleUser.setFullName("Test User");
        sampleUser.setEmail("test@example.com");
    }

    @Test
    public void testRegisterUser_Success() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("plainPassword")).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User registered = userService.registerNewUser("testuser", "plainPassword", "Test User", "test@example.com");

        assertNotNull(registered);
        assertEquals("testuser", registered.getUsername());
        assertEquals("hashedPassword", registered.getPassword());
        assertEquals("test@example.com", registered.getEmail());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    public void testRegisterUser_DuplicateUsername_ThrowsException() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(sampleUser));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            userService.registerNewUser("testuser", "plainPassword", "Test User", "test@example.com");
        });

        assertEquals("Username already exists!", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    public void testUpdateUser_Success() {
        User existingUser = new User();
        existingUser.setUsername("testuser");
        existingUser.setFullName("Old Name");
        existingUser.setEmail("old@example.com");
        existingUser.setPassword("oldHashed");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.updateUser("testuser", "New Name", "new@example.com", "");

        assertEquals("New Name", result.getFullName());
        assertEquals("new@example.com", result.getEmail());
        assertEquals("oldHashed", result.getPassword()); // password unchanged
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    public void testUpdateUser_WithNewPassword() {
        User existingUser = new User();
        existingUser.setUsername("testuser");
        existingUser.setFullName("Old Name");
        existingUser.setEmail("old@example.com");
        existingUser.setPassword("oldHashed");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.encode("newPassword")).thenReturn("newHashed");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.updateUser("testuser", "New Name", "new@example.com", "newPassword");

        assertEquals("New Name", result.getFullName());
        assertEquals("new@example.com", result.getEmail());
        assertEquals("newHashed", result.getPassword()); // password changed
        verify(userRepository, times(1)).save(any(User.class));
    }
}
