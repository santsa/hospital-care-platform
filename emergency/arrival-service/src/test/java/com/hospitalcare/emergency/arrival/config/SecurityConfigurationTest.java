package com.hospitalcare.emergency.arrival.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collection;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

class SecurityConfigurationTest {

    private final SecurityConfiguration configuration = new SecurityConfiguration();

    @Test
    void grants_a_role_for_each_entry_of_the_roles_claim() {
        Jwt token = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject("clerk-001")
                .claim("roles", List.of("ADMISSION_CLERK", "OFFLINE_ACCESS"))
                .build();

        var authentication = configuration.jwtAuthenticationConverter().convert(token);

        assertThat(roles(authentication.getAuthorities()))
                .containsExactlyInAnyOrder("ROLE_ADMISSION_CLERK", "ROLE_OFFLINE_ACCESS");
    }

    @Test
    void grants_no_role_when_the_token_has_no_roles_claim() {
        Jwt token = Jwt.withTokenValue("token").header("alg", "RS256").subject("clerk-001").build();

        var authentication = configuration.jwtAuthenticationConverter().convert(token);

        assertThat(roles(authentication.getAuthorities())).isEmpty();
    }

    /** Role authorities only: Spring Security also grants a factor authority (FACTOR_BEARER) to every bearer token. */
    private static List<String> roles(Collection<? extends GrantedAuthority> authorities) {
        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .toList();
    }
}
