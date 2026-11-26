
package co.com.bancoomeva.backlog.security;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtValidationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtValidationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String header = request.getHeader(
                TokenJwtConfig.HEADER_AUTHORIZATION
        );

        if (header == null
                || !header.startsWith(
                        TokenJwtConfig.PREFIX_TOKEN)) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(
                TokenJwtConfig.PREFIX_TOKEN.length()
        );

        try {

            // ==============================================
            // VALIDAR FIRMA Y VIGENCIA DEL JWT
            // ==============================================

            Claims claims = Jwts.parser()
                    .verifyWith(jwtService.getSecretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String username = claims.getSubject();

            if (username == null || username.isBlank()) {
                throw new IllegalArgumentException(
                        "El JWT no contiene un usuario válido");
            }

            // ==============================================
            // RECUPERAR AUTORIDADES DEL JWT
            // ==============================================

            Object authoritiesClaim = claims.get("authorities");

            List<SimpleGrantedAuthority> authorities =
                    convertirAutoridades(authoritiesClaim);

            // ==============================================
            // REGISTRAR USUARIO AUTENTICADO
            // ==============================================

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            username.trim(),
                            null,
                            authorities
                    );

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

            filterChain.doFilter(request, response);

        } catch (JwtException | IllegalArgumentException e) {

            SecurityContextHolder.clearContext();

            response.setStatus(
                    HttpServletResponse.SC_UNAUTHORIZED
            );

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            response.getWriter().write(
                    """
                    {
                      "status": 401,
                      "error": "Unauthorized",
                      "message": "El token JWT no es válido o ha expirado."
                    }
                    """
            );
        }
    }

    // =====================================================
    // CONVERTIR AUTORIDADES DEL JWT
    // =====================================================

    private List<SimpleGrantedAuthority> convertirAutoridades(
            Object authoritiesClaim) {

        if (!(authoritiesClaim instanceof Collection<?> roles)) {
            return List.of();
        }

        List<SimpleGrantedAuthority> authorities =
                new ArrayList<>();

        for (Object rol : roles) {

            if (!(rol instanceof String valor)) {
                continue;
            }

            String autoridad = valor.trim();

            if (autoridad.isBlank()) {
                continue;
            }

            // Conservar la autoridad original del token.
            authorities.add(
                    new SimpleGrantedAuthority(autoridad)
            );

            // Normalizar exclusivamente los roles conocidos
            // de Backlog Hub, sin conceder roles adicionales.
            if (esRolBacklogHub(autoridad)
                    && !autoridad.startsWith("ROLE_")) {

                authorities.add(
                        new SimpleGrantedAuthority(
                                "ROLE_" + autoridad
                        )
                );
            }
        }

        return authorities.stream()
                .distinct()
                .toList();
    }

    // =====================================================
    // ROLES RECONOCIDOS POR BACKLOG HUB
    // =====================================================

    private boolean esRolBacklogHub(String autoridad) {

        return "BACKLOG_HUB_ADMIN".equals(autoridad)
                || "BACKLOG_HUB_LIDER".equals(autoridad)
                || "BACKLOG_HUB_EXPERTO_FUNCIONAL".equals(autoridad)
                || "BACKLOG_HUB_EJECUTIVO".equals(autoridad)
                || "BACKLOG_HUB_CONSULTA".equals(autoridad);
    }
}
