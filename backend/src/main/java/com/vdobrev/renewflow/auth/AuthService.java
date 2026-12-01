package com.vdobrev.renewflow.auth;

import com.vdobrev.renewflow.common.BusinessException;
import com.vdobrev.renewflow.common.ErrorCode;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository users;
    private final JwtService jwtService;
    private final ApplicationEventPublisher events;

    AuthService(
            AuthenticationManager authenticationManager,
            AppUserRepository users,
            JwtService jwtService,
            ApplicationEventPublisher events) {
        this.authenticationManager = authenticationManager;
        this.users = users;
        this.jwtService = jwtService;
        this.events = events;
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
        } catch (AuthenticationException e) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS, "Invalid username or password");
        }
        var user = activeUser(request.username(), ErrorCode.INVALID_CREDENTIALS);
        events.publishEvent(new UserLoggedInEvent(user.getId(), user.getUsername()));
        return jwtService.issueTokens(user);
    }

    @Transactional(readOnly = true)
    public TokenResponse refresh(RefreshRequest request) {
        var username = jwtService.usernameFromRefreshToken(request.refreshToken());
        return jwtService.issueTokens(activeUser(username, ErrorCode.INVALID_TOKEN));
    }

    @Transactional(readOnly = true)
    public UserResponse currentUser(String username) {
        return UserResponse.from(activeUser(username, ErrorCode.INVALID_TOKEN));
    }

    private AppUser activeUser(String username, ErrorCode errorCode) {
        return users.findByUsername(username)
                .filter(AppUser::isActive)
                .orElseThrow(() -> new BusinessException(errorCode, "The user is unknown or disabled"));
    }
}
