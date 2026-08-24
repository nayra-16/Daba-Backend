package com.oseor.daba.auth.service;

import com.oseor.daba.auth.dto.AuthResponse;
import com.oseor.daba.auth.dto.LoginRequest;
import com.oseor.daba.auth.dto.LogoutRequest;
import com.oseor.daba.auth.dto.RefreshTokenRequest;
import com.oseor.daba.auth.dto.RegisterRequest;
import com.oseor.daba.exception.BusinessException;
import com.oseor.daba.exception.UnauthorizedException;
import com.oseor.daba.security.JwtService;
import com.oseor.daba.security.TokenBlacklistService;
import com.oseor.daba.user.entity.User;
import com.oseor.daba.user.mapper.UserMapper;
import com.oseor.daba.user.repository.RoleRepository;
import com.oseor.daba.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final UserMapper userMapper;
    private final TokenBlacklistService tokenBlacklistService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email déjà utilisé");
        }

        Optional<com.oseor.daba.user.entity.Role> defaultRoleOpt = roleRepository.findByName("EMPLOYE");
        if (defaultRoleOpt.isEmpty()) {
            throw new BusinessException("Le rôle par défaut EMPLOYE n'existe pas en base");
        }
        com.oseor.daba.user.entity.Role defaultRole = defaultRoleOpt.get();

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .enabled(true)
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .build();
        user.getRoles().add(defaultRole);

        User savedUser = userRepository.save(user);
        return buildAuthResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (AuthenticationException ex) {
            throw new UnauthorizedException("Identifiants incorrects");
        }
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Identifiants incorrects"));
        if (!user.isEnabled()) {
            throw new UnauthorizedException("Compte désactivé");
        }
        return buildAuthResponse(user);
    }

    /**
     * Vérifie le refresh token, régénère un nouvel access token + un nouveau
     * refresh token (rotation), et retourne l'utilisateur courant.
     *
     * Le refresh token doit être :
     * - non expiré (validé via JwtService.isTokenValid)
     * - émis pour un utilisateur existant et toujours actif
     */
    @Transactional(readOnly = true)
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new UnauthorizedException("Refresh token manquant");
        }

        String email;
        try {
            email = jwtService.extractUsername(refreshToken);
        } catch (Exception ex) {
            log.warn("Refresh token invalide: {}", ex.getMessage());
            throw new UnauthorizedException("Refresh token invalide");
        }

        if (email == null || email.isBlank()) {
            throw new UnauthorizedException("Refresh token invalide");
        }

        UserDetails userDetails;
        try {
            userDetails = userDetailsService.loadUserByUsername(email);
        } catch (Exception ex) {
            log.warn("Utilisateur introuvable pour le refresh: {}", email);
            throw new UnauthorizedException("Utilisateur introuvable");
        }

        if (!jwtService.isTokenValid(refreshToken, userDetails)) {
            throw new UnauthorizedException("Refresh token expiré ou invalide");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Utilisateur introuvable"));

        if (!user.isEnabled()) {
            throw new UnauthorizedException("Compte désactivé");
        }

        log.info("Refresh token validé avec succès pour l'utilisateur: {}", email);
        return buildAuthResponse(user);
    }

    /**
     * Révoque les tokens fournis (access + refresh) côté serveur.
     * Le frontend doit ensuite vider son propre AuthContext (user + localStorage).
     *
     * Si le accessToken est déjà expiré naturellement, il est inutile de
     * le blacklister (le JwtAuthenticationFilter le rejettera de toute façon
     * via la vérification d'expiration). On essaie tout de même pour la
     * défense en profondeur.
     */
    public void logout(LogoutRequest request) {
        if (request == null) {
            return;
        }
        long expirationEpoch = System.currentTimeMillis() + jwtService.getExpirationTime();
        if (request.getAccessToken() != null && !request.getAccessToken().isBlank()) {
            tokenBlacklistService.revoke(request.getAccessToken(), expirationEpoch);
        }
        if (request.getRefreshToken() != null && !request.getRefreshToken().isBlank()) {
            // Le refresh token a une durée de vie 7x plus longue (configuré dans JwtService)
            // On utilise donc une expiration étendue approximative : expiration access + refresh window
            long refreshExpirationEpoch = System.currentTimeMillis()
                    + jwtService.getExpirationTime() // access lifetime (24h)
                    + (jwtService.getExpirationTime() * 7L); // approximation refresh lifetime (7j)
            tokenBlacklistService.revoke(request.getRefreshToken(), refreshExpirationEpoch);
        }
        log.info("Logout effectué : {} token(s) révoqué(s)",
                (request.getAccessToken() != null && !request.getAccessToken().isBlank() ? 1 : 0)
                + (request.getRefreshToken() != null && !request.getRefreshToken().isBlank() ? 1 : 0));
    }

    // ===================== Helpers =====================

    private AuthResponse buildAuthResponse(User user) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String accessToken = jwtService.generateToken(userDetails);
        String newRefreshToken = jwtService.generateRefreshToken(userDetails);
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationTime())
                .user(userMapper.toAuthResponse(user))
                .build();
    }
}
