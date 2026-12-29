
package tn.esprit.UsersService.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtRoleConverter jwtRoleConverter;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Actuator : Eureka Health Check
                        .requestMatchers(
                                "/actuator/health",
                                "/actuator/health/**"
                        ).permitAll()

                        // Swagger : documentation locale
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Profil utilisateur connecte
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/utilisateurs/me"
                        ).hasAnyRole("ADMIN", "USER")

                        // Communication synchrone locale
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/utilisateurs/*/exists"
                        ).permitAll()

                        // Gestion des utilisateurs
                        .requestMatchers(
                                "/api/utilisateurs/**"
                        ).hasRole("ADMIN")

                        // Gestion des roles
                        .requestMatchers(
                                "/api/roles/**"
                        ).hasRole("ADMIN")

                        // Gestion des cles API
                        .requestMatchers(
                                "/api/cles-api/**"
                        ).hasRole("ADMIN")

                        // Autres endpoints
                        .anyRequest().denyAll()
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtRoleConverter
                                )
                        )
                );

        return http.build();
    }
}
