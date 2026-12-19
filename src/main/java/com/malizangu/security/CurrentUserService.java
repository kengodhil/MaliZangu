package com.malizangu.security;

import com.malizangu.common.exception.BusinessException;
import com.malizangu.modules.auth.domain.User;
import com.malizangu.modules.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    public String requireEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal() == null
                || "anonymousUser".equals(auth.getPrincipal())) {
            throw new BusinessException("Authentication required");
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof UserDetails ud) {
            return ud.getUsername();
        }
        return principal.toString();
    }

    public User requireUser() {
        return userRepository.findByEmailIgnoreCase(requireEmail())
                .orElseThrow(() -> new BusinessException("User account not found"));
    }

    public UUID requireUserId() {
        return requireUser().getId();
    }
}
