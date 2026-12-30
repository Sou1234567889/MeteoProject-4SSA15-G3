package tn.esprit.localisation.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtRoleConverterTests {

    private final JwtRoleConverter converter = new JwtRoleConverter();

    private Jwt jwtWithRoles(List<String> roles) {
        return Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject("keycloak-id")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60))
                .claim("realm_access", Map.of("roles", roles))
                .build();
    }

    private Set<String> authoritiesOf(JwtAuthenticationToken token) {
        return token.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
    }

    @Test
    void mapsAdminRole() {
        Set<String> authorities = authoritiesOf((JwtAuthenticationToken) converter.convert(jwtWithRoles(List.of("ADMIN"))));
        assertTrue(authorities.contains("ROLE_ADMIN"));
    }

    @Test
    void mapsUserRole() {
        Set<String> authorities = authoritiesOf((JwtAuthenticationToken) converter.convert(jwtWithRoles(List.of("USER"))));
        assertTrue(authorities.contains("ROLE_USER"));
    }

    @Test
    void ignoresUnknownRoles() {
        JwtAuthenticationToken token = (JwtAuthenticationToken) converter.convert(jwtWithRoles(List.of("MANAGER")));
        assertEquals(0, token.getAuthorities().size());
        assertEquals("keycloak-id", token.getName());
    }
}
