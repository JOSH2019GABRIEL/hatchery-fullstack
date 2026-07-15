package com.yusbarix.hatchery.service;

import com.yusbarix.hatchery.dto.auth.LoginRequest;
import com.yusbarix.hatchery.dto.auth.LoginResponse;
import com.yusbarix.hatchery.security.JwtService;
import com.yusbarix.hatchery.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String token = jwtService.generateToken(principal);

        return new LoginResponse(
                token,
                principal.getId(),
                principal.getUsername(),
                principal.getUser().getFullName(),
                principal.getUser().getRole().name());
    }
}
