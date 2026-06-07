package org.example.ptit_cntt1_it211_session20_ex1.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.ptit_cntt1_it211_session20_ex1.repository.TokenRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LogoutService implements LogoutHandler {

    private final TokenRepository tokenRepository;

    @Override
    public void logout(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) {
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return;
        }
        jwt = authHeader.substring(7);
        var storedToken = tokenRepository.findByTokenValue(jwt)
                .orElse(null);
        if (storedToken != null) {
            // Requirement 4.4: Find all active tokens and revoke them using Stream API
            var employee = storedToken.getEmployee();
            var validUserTokens = tokenRepository.findAllValidTokenByEmployee(employee.getId());
            if (!validUserTokens.isEmpty()) {
                validUserTokens.forEach(token -> {
                    token.setExpired(true);
                    token.setRevoked(true);
                });
                tokenRepository.saveAll(validUserTokens);
                SecurityContextHolder.clearContext();
            }
        }
    }
}
