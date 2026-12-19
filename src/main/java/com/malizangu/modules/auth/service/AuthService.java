package com.malizangu.modules.auth.service;

import com.malizangu.common.exception.BusinessException;
import com.malizangu.modules.auth.domain.Role;
import com.malizangu.modules.auth.domain.User;
import com.malizangu.modules.auth.domain.UserStatus;
import com.malizangu.modules.auth.dto.AuthResponse;
import com.malizangu.modules.auth.dto.LoginRequest;
import com.malizangu.modules.auth.dto.RegisterRequest;
import com.malizangu.modules.auth.dto.UpdateProfileRequest;
import com.malizangu.modules.auth.dto.UserProfileResponse;
import com.malizangu.modules.auth.repository.RoleRepository;
import com.malizangu.modules.auth.repository.UserRepository;
import com.malizangu.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BusinessException("Email is already registered");
        }

        Role ownerRole = roleRepository.findByCode("PROPERTY_OWNER")
                .orElseThrow(() -> new BusinessException("Default role PROPERTY_OWNER is not seeded"));

        User user = new User();
        user.setEmail(request.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setPhone(request.phone());
        user.setStatus(UserStatus.ACTIVE);
        user.setRoles(Set.of(ownerRole));

        userRepository.save(user);

        List<String> roles = user.getRoles().stream().map(Role::getCode).toList();
        UserDetails principal = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles(roles.toArray(String[]::new))
                .build();

        String token = jwtService.generateToken(principal, roles);
        return AuthResponse.bearer(token, user.getId(), user.getEmail(), user.getFullName(), roles);
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password())
        );

        UserDetails principal = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new BusinessException("User not found"));

        List<String> roles = user.getRoles().stream().map(Role::getCode).toList();
        String token = jwtService.generateToken(principal, roles);
        return AuthResponse.bearer(token, user.getId(), user.getEmail(), user.getFullName(), roles);
    }

    @Transactional
    public UserProfileResponse updateProfile(String email, UpdateProfileRequest request) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BusinessException("User not found"));
        if (request.fullName() != null && !request.fullName().isBlank()) {
            user.setFullName(request.fullName().trim());
        }
        if (request.phone() != null) {
            user.setPhone(request.phone().isBlank() ? null : request.phone().trim());
        }
        userRepository.save(user);
        return me(user.getEmail());
    }

    @Transactional(readOnly = true)
    public UserProfileResponse me(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BusinessException("User not found"));
        List<String> roles = user.getRoles().stream().map(Role::getCode).toList();
        return new UserProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getStatus().name(),
                user.isEmailVerified(),
                roles
        );
    }
}
