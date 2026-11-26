
package co.com.bancoomeva.backlog.security;

import java.util.List;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableMethodSecurity
public class SpringSecurityConfig {

    // =====================================================
    // SECURITY FILTER CHAIN
    // =====================================================

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtService jwtService
    ) throws Exception {

        JwtValidationFilter jwtValidationFilter =
            new JwtValidationFilter(jwtService);

        return http

            // =================================================
            // CORS
            // =================================================

            .cors(cors ->
                cors.configurationSource(
                    corsConfigurationSource()
                )
            )

            // =================================================
            // CSRF - API REST STATELESS
            // =================================================

            .csrf(csrf ->
                csrf.disable()
            )

            // =================================================
            // SESIONES
            // =================================================

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            // =================================================
            // AUTORIZACION HTTP
            // =================================================

            .authorizeHttpRequests(auth -> auth

                // Permitir despachos internos de errores.
                // Evita que /error quede bloqueado por
                // las reglas de autenticacion generales.
                .dispatcherTypeMatchers(
                    DispatcherType.ERROR
                ).permitAll()

                // Preflight CORS
                .requestMatchers(
                    HttpMethod.OPTIONS,
                    "/**"
                ).permitAll()

                // Login publico
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/login"
                ).permitAll()

                // Usuario autenticado
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/auth/me"
                ).authenticated()

                // Demas endpoints protegidos
                .anyRequest()
                .authenticated()
            )

            // =================================================
            // JWT VALIDATION FILTER
            // =================================================

            .addFilterBefore(
                jwtValidationFilter,
                UsernamePasswordAuthenticationFilter.class
            )

            // =================================================
            // HTTP BASIC DESACTIVADO
            // =================================================

            .httpBasic(httpBasic ->
                httpBasic.disable()
            )

            // =================================================
            // FORM LOGIN DESACTIVADO
            // =================================================

            .formLogin(form ->
                form.disable()
            )

            .build();
    }

    // =====================================================
    // CORS
    // =====================================================

    @Bean
    CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config =
            new CorsConfiguration();

        // =================================================
        // ORIGENES PERMITIDOS
        // =================================================

        config.setAllowedOrigins(
            List.of(
                "http://localhost:4200",
                "https://earnest-sprinkles-17d5c1.netlify.app",
                "https://webappspruebas.devbancoomeva.co"
            )
        );

        // =================================================
        // METODOS HTTP PERMITIDOS
        // =================================================

        config.setAllowedMethods(
            List.of(
                "GET",
                "POST",
                "PUT",
                "DELETE",
                "PATCH",
                "OPTIONS"
            )
        );

        // =================================================
        // HEADERS PERMITIDOS
        // =================================================

        config.setAllowedHeaders(
            List.of(
                "Authorization",
                "Content-Type"
            )
        );

        // =================================================
        // HEADERS EXPUESTOS
        // =================================================

        config.setExposedHeaders(
            List.of(
                "Authorization"
            )
        );

        // =================================================
        // CREDENCIALES
        // =================================================

        config.setAllowCredentials(true);

        // =================================================
        // REGISTRAR CONFIGURACION CORS
        // =================================================

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
            "/**",
            config
        );

        return source;
    }
}
