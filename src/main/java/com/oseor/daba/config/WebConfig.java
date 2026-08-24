package com.oseor.daba.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration Web MVC globale du backend DABA.
 *
 * IMPORTANT — CORS :
 * La configuration CORS est centralisée dans {@link SecurityConfig#corsConfigurationSource()}
 * qui couvre l'intégralité des endpoints (/**), expose GET/POST/PUT/PATCH/DELETE/OPTIONS,
 * autorise explicitement http://localhost:5173 et les headers Authorization/Content-Type/Accept,
 * avec allowCredentials(true) compatible avec l'authentification JWT.
 *
 * Aucun mapping CORS n'est défini ici afin d'éviter une configuration concurrente
 * incomplète qui bloquerait les requêtes preflight (notamment PATCH).
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    // CORS : voir SecurityConfig#corsConfigurationSource()
}
