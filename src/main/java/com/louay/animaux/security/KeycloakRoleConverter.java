package com.louay.animaux.security;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

/**
 * Convertisseur de JWT Keycloak vers Spring Security.
 * Extrait les rôles de:
 * 1. realm_access (rôles au niveau du realm)
 * 2. resource_access[client_id] (rôles au niveau du client)
 * Et les convertit en GrantedAuthority.
 */
@Component
public class KeycloakRoleConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final JwtGrantedAuthoritiesConverter jwtGrantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        // Récupérer les rôles de realm_access (rôles au niveau du realm)
        Collection<GrantedAuthority> authorities = extractRealmRoles(jwt);
        
        // Ajouter les rôles de resource_access (rôles au niveau du client)
        authorities.addAll(extractClientRoles(jwt));

        // Ajouter aussi les rôles de la rubrique scope (email, profile, etc.)
        authorities = Stream.concat(
                jwtGrantedAuthoritiesConverter.convert(jwt).stream(),
                authorities.stream()
        ).collect(Collectors.toSet());

        // Récupérer le username préféré (preferred_username)
        String username = jwt.getClaim("preferred_username");
        
        System.out.println("✅ JWT Username: " + username);
        System.out.println("✅ JWT Authorities: " + authorities);

        return new JwtAuthenticationToken(jwt, authorities, username);
    }

    /**
     * Extrait les rôles de realm_access (rôles au niveau du realm)
     */
    private Collection<GrantedAuthority> extractRealmRoles(Jwt jwt) {
        Map<String, Object> realmAccess = (Map<String, Object>) jwt.getClaims().get("realm_access");
        
        if (realmAccess == null || realmAccess.isEmpty()) {
            System.out.println("⚠️ realm_access not found in JWT");
            return List.of();
        }

        List<String> roles = (List<String>) realmAccess.get("roles");
        if (roles == null || roles.isEmpty()) {
            System.out.println("⚠️ No roles in realm_access");
            return List.of();
        }

        System.out.println("✅ Realm roles found: " + roles);
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                .collect(Collectors.toList());
    }

    /**
     * Extrait les rôles de resource_access[client_id] (rôles au niveau du client)
     */
    private Collection<GrantedAuthority> extractClientRoles(Jwt jwt) {
        Map<String, Object> resourceAccess = (Map<String, Object>) jwt.getClaims().get("resource_access");
        
        if (resourceAccess == null || resourceAccess.isEmpty()) {
            System.out.println("⚠️ resource_access not found in JWT");
            return List.of();
        }

        // Essayer avec le client ID 'animaux-app'
        Map<String, Object> clientRoles = (Map<String, Object>) resourceAccess.get("animaux-app");
        
        if (clientRoles == null || clientRoles.isEmpty()) {
            System.out.println("⚠️ No 'animaux-app' client roles in resource_access");
            // Afficher ce qu'il y a dans resource_access pour debug
            System.out.println("Available clients in resource_access: " + resourceAccess.keySet());
            return List.of();
        }

        List<String> roles = (List<String>) clientRoles.get("roles");
        if (roles == null || roles.isEmpty()) {
            System.out.println("⚠️ No roles in animaux-app client");
            return List.of();
        }

        System.out.println("✅ Client roles (animaux-app) found: " + roles);
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                .collect(Collectors.toList());
    }
}
