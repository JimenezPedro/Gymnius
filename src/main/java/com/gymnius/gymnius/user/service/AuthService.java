package com.gymnius.gymnius.user.service;



import com.gymnius.gymnius.security.JwtService;
import com.gymnius.gymnius.user.dto.AuthResponse;
import com.gymnius.gymnius.user.dto.LoginRequest;
import com.gymnius.gymnius.user.dto.RegisterRequest;
import com.gymnius.gymnius.user.model.Role;
import com.gymnius.gymnius.user.model.User;
import com.gymnius.gymnius.user.model.UserProfile;
import com.gymnius.gymnius.user.repository.UserProfileRepository;
import com.gymnius.gymnius.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("El email ya está registrado");
        }
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("El nombre de usuario ya está en uso");
        }

        Role assignedRole = (request.role() != null) ? request.role() : Role.USER;

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(assignedRole)
                .build();

        User savedUser = userRepository.save(user);

        UserProfile emptyProfile = UserProfile.builder()
                .user(savedUser)
                .build();
        userProfileRepository.save(emptyProfile);

        String jwtToken = jwtService.generateToken(savedUser);

        return new AuthResponse(
                jwtToken,
                savedUser.getId(),
                savedUser.getDisplayUsername(),
                savedUser.getEmail(),
                savedUser.getRole()
        );
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Credenciales inválidas"));

        String jwtToken = jwtService.generateToken(user);

        return new AuthResponse(
                jwtToken,
                user.getId(),
                user.getDisplayUsername(),
                user.getEmail(),
                user.getRole()
        );
    }
}