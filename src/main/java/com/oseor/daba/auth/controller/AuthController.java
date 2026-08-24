package com.oseor.daba.auth.controller;

import com.oseor.daba.auth.dto.AuthResponse;
import com.oseor.daba.auth.dto.LoginRequest;
import com.oseor.daba.auth.dto.LogoutRequest;
import com.oseor.daba.auth.dto.RefreshTokenRequest;
import com.oseor.daba.auth.dto.RegisterRequest;
import com.oseor.daba.auth.service.AuthService;
import com.oseor.daba.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "APIs for authentication and registration")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(ApiResponse.success("Inscription réussie", response));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate a user")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Connexion réussie", response));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token using a valid refresh token",
               description = "Vérifie le refresh token, génère un nouvel access token (et rotation du refresh token) et retourne l'utilisateur courant.")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success("Token rafraîchi avec succès", response));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout : révoque les tokens côté serveur (blacklist)",
               description = "Le frontend envoie l'access token et le refresh token. " +
                       "Le backend les ajoute à la blacklist (in-memory, Redis-ready). " +
                       "Le frontend doit ensuite vider son AuthContext et son localStorage.")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestBody(required = false) LogoutRequest request) {
        authService.logout(request);
        return ResponseEntity.ok(ApiResponse.success("Déconnexion réussie", null));
    }
}
