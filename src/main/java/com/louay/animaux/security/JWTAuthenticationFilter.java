package com.louay.animaux.security;

import java.util.List;

/**
 * OBSOLÈTE - Migration vers OAuth2 Resource Server Keycloak
 * 
 * Ce fichier n'est plus utilisé. L'authentification JWT est maintenant gérée par
 * Spring Security OAuth2 Resource Server avec KeycloakRoleConverter.
 * 
 * À supprimer ou archiver lors du nettoyage du projet.
 */
@Deprecated
public class JWTAuthenticationFilter {
    // Classe obsolète - conservée pour compatibilité
    
    /**
     * OBSOLÈTE - Cette méthode n'est plus utilisée.
     * Pour l'authentification, utilisez directement Keycloak.
     */
    @Deprecated
    public static String generateToken(String username, List<String> roles) {
        // Retour un token vide ou une exception
        throw new UnsupportedOperationException(
            "generateToken() est obsolète. L'authentification est gérée par Keycloak OAuth2 Resource Server."
        );
    }
}