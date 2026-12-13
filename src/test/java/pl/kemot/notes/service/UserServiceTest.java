package pl.kemot.notes.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import pl.kemot.notes.model.user.User;
import pl.kemot.notes.model.user.dto.AuthResponse;
import pl.kemot.notes.model.user.dto.LoginRequest;
import pl.kemot.notes.model.user.dto.RegisterRequest;
import pl.kemot.notes.model.user.dto.UserResponse;
import pl.kemot.notes.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserService userService;

    private RegisterRequest registerRequest(String email) {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("  Jan  ");
        request.setEmail(email);
        request.setPassword("secret123");
        return request;
    }

    private LoginRequest loginRequest(String email, String password) {
        LoginRequest request = new LoginRequest();
        request.setEmail(email);
        request.setPassword(password);
        return request;
    }

    @Test
    void registerUser_normalizesEmailAndHashesPassword() {
        when(userRepository.existsByEmail("jan@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("HASH");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        UserResponse response = userService.registerUser(registerRequest("  Jan@Example.COM "));

        assertEquals(1L, response.getId());
        assertEquals("Jan", response.getUsername());
        assertEquals("jan@example.com", response.getEmail());
        verify(passwordEncoder).encode("secret123");
    }

    @Test
    void registerUser_existingEmail_throwsConflict() {
        when(userRepository.existsByEmail("jan@example.com")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> userService.registerUser(registerRequest("jan@example.com")));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginUser_validCredentials_returnsToken() {
        User user = new User();
        user.setId(5L);
        user.setUsername("Jan");
        user.setEmail("jan@example.com");
        user.setPasswordHash("HASH");

        when(userRepository.findByEmail("jan@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "HASH")).thenReturn(true);
        when(jwtService.generateToken(5L)).thenReturn("TOKEN");

        AuthResponse response = userService.loginUser(loginRequest("jan@example.com", "secret123"));

        assertEquals("TOKEN", response.getToken());
        assertEquals("Jan", response.getUser().getUsername());
    }

    @Test
    void loginUser_wrongPassword_throwsUnauthorized() {
        User user = new User();
        user.setId(5L);
        user.setPasswordHash("HASH");

        when(userRepository.findByEmail("jan@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("bad", "HASH")).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> userService.loginUser(loginRequest("jan@example.com", "bad")));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void loginUser_unknownEmail_throwsUnauthorized() {
        when(userRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> userService.loginUser(loginRequest("nobody@example.com", "x")));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }
}
