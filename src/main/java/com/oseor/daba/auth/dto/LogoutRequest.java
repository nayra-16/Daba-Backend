package com.oseor.daba.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LogoutRequest {

    /**
     * Token d'accès à révoquer (recommandé).
     * Si null ou vide, le logout est traité comme "best-effort" : le backend
     * retourne 200 mais ne peut pas révoquer un token qu'il n'a pas reçu.
     */
    private String accessToken;

    /**
     * Refresh token à révoquer (recommandé).
     */
    private String refreshToken;
}
