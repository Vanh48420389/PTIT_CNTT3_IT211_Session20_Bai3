package org.example.it211_session20_bai3.service;

import lombok.RequiredArgsConstructor;
import org.example.it211_session20_bai3.model.entity.AppUser;
import org.example.it211_session20_bai3.model.entity.UserToken;
import org.example.it211_session20_bai3.repository.AppUserRepository;
import org.example.it211_session20_bai3.repository.UserTokenRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AppUserRepository userRepository;
    private final UserTokenRepository tokenRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public Map<String, String> login(String username, String password) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        AppUser user = userRepository.findByUsername(username).orElseThrow();

        String accessToken = jwtService.generateToken(user, List.of("ROLE_USER"));
        String refreshToken = jwtService.generateRefreshToken(user);

        revokeAllUserTokens(user);

        UserToken userToken = new UserToken();
        userToken.setUser(user);
        userToken.setAccessToken(accessToken);
        userToken.setRefreshToken(refreshToken);
        userToken.setRevoked(false);
        userToken.setExpired(false);
        tokenRepository.save(userToken);

        return Map.of("accessToken", accessToken, "refreshToken", refreshToken);
    }

    public Map<String, String> refresh(String refreshToken) {
        String username = jwtService.extractUsername(refreshToken);
        AppUser user = userRepository.findByUsername(username).orElseThrow();

        boolean isValidDb = tokenRepository.findByRefreshToken(refreshToken)
                .map(t -> !t.isRevoked() && !t.isExpired())
                .orElse(false);

        if (jwtService.isTokenValid(refreshToken, user) && isValidDb) {
            String newAccessToken = jwtService.generateToken(user, List.of("ROLE_USER"));

            UserToken userToken = tokenRepository.findByRefreshToken(refreshToken).orElseThrow();
            userToken.setAccessToken(newAccessToken);
            tokenRepository.save(userToken);

            return Map.of("accessToken", newAccessToken, "refreshToken", refreshToken);
        }
        throw new RuntimeException("Invalid refresh token");
    }

    public void logout(String accessToken) {
        tokenRepository.findByAccessToken(accessToken).ifPresent(session -> {
            List<UserToken> validTokens = tokenRepository.findAllValidTokensByUser(session.getUser().getId());

            validTokens.stream().forEach(t -> {
                t.setRevoked(true);
                t.setExpired(true);
            });
            tokenRepository.saveAll(validTokens);
            SecurityContextHolder.clearContext();
        });
    }

    private void revokeAllUserTokens(AppUser user) {
        List<UserToken> validTokens = tokenRepository.findAllValidTokensByUser(user.getId());
        if (validTokens.isEmpty()) return;
        validTokens.stream().forEach(t -> {
            t.setRevoked(true);
            t.setExpired(true);
        });
        tokenRepository.saveAll(validTokens);
    }
}