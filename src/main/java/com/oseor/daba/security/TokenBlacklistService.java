package com.oseor.daba.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service de révocation des tokens JWT.
 *
 * Implémentation actuelle : ConcurrentHashMap en mémoire.
 * - Suffit pour une instance unique de backend (développement, PME).
 * - Ne survit pas à un redémarrage du serveur (volontaire : les tokens expirés
 *   avant le redémarrage sont de toute façon inutilisables).
 * - Prêt à être remplacé par un store Redis (cluster-safe, persistant) en
 *   branchant la même interface, sans toucher au reste de l'application.
 *
 * Clé : le token complet (substring après "Bearer ").
 * Valeur : epoch (ms) d'expiration naturelle du token. Permet le nettoyage
 *          automatique (ScheduledFuture) pour éviter l'accumulation.
 */
@Slf4j
@Service
public class TokenBlacklistService {

    private final ConcurrentHashMap<String, Long> revokedTokens = new ConcurrentHashMap<>();

    /**
     * Révoque un access token jusqu'à sa date d'expiration naturelle.
     */
    public void revoke(String token, long expirationEpochMillis) {
        if (token == null || token.isBlank()) {
            return;
        }
        revokedTokens.put(token, expirationEpochMillis);
        log.info("Token révoqué (expiration naturelle : {})", new Date(expirationEpochMillis));
    }

    /**
     * Révoque tous les tokens connus d'un utilisateur (logout global).
     * Pour l'instant, l'implémentation en mémoire ne garde pas l'historique
     * des tokens par utilisateur : la révocation "tous les tokens de cet
     * utilisateur" se fait donc au niveau du filtre (rejet si token blacklisté).
     *
     * Cette méthode reste en signature pour brancher une implémentation Redis
     * qui maintiendrait un set de tokens par userId.
     */
    public void revokeAllForUser(String userEmail) {
        log.info("Demande de révocation globale pour l'utilisateur : {}", userEmail);
        // No-op pour l'implémentation in-memory. À enrichir avec Redis.
    }

    public boolean isRevoked(String token) {
        if (token == null) return false;
        Long expirationEpoch = revokedTokens.get(token);
        if (expirationEpoch == null) {
            return false;
        }
        // Si le token était déjà expiré naturellement, on peut le nettoyer
        if (System.currentTimeMillis() >= expirationEpoch) {
            revokedTokens.remove(token);
            return false;
        }
        return true;
    }

    /**
     * Nettoyage périodique des entrées expirées (appelable par un @Scheduled).
     */
    public int purgeExpired() {
        long now = System.currentTimeMillis();
        int before = revokedTokens.size();
        revokedTokens.entrySet().removeIf(entry -> now >= entry.getValue());
        int removed = before - revokedTokens.size();
        if (removed > 0) {
            log.debug("Blacklist purgée : {} entrées expirées supprimées", removed);
        }
        return removed;
    }

    public int size() {
        return revokedTokens.size();
    }
}
