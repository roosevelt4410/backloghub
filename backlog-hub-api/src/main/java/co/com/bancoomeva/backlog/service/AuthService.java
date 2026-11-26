package co.com.bancoomeva.backlog.service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import co.com.bancoomeva.backlog.dto.auth.ExternalProfileAuthRequest;
import co.com.bancoomeva.backlog.dto.auth.ExternalProfileAuthResponse;
import co.com.bancoomeva.backlog.dto.auth.LoginRequest;
import co.com.bancoomeva.backlog.dto.auth.LoginResponse;
import co.com.bancoomeva.backlog.security.JwtService;

@Service
public class AuthService {

    private final ExternalProfileAuthService externalProfileAuthService;
    private final JwtService jwtService;

    // =========================================================
    // PROFILE MANAGER
    // =========================================================

    @Value("${api.profile.application}")
    private String aplicacionProfile;

    // =========================================================
    // ROL DE DESARROLLO
    // =========================================================
    //
    // SOLO se utiliza temporalmente mientras Profile Manager
    // todavía no tenga configurados los roles definitivos
    // de Backlog Hub.
    //
    // Valores permitidos:
    //
    // ADMIN
    // GESTOR
    // CONSULTA
    //
    // Ejemplo:
    //
    // app.security.dev-role=CONSULTA
    //
    // IMPORTANTE:
    // La autenticación del usuario sigue siendo REAL contra
    // Profile Manager. Solamente estamos reemplazando el rol
    // que irá dentro del JWT de Backlog Hub.
    // =========================================================

  

    public AuthService(
            ExternalProfileAuthService externalProfileAuthService,
            JwtService jwtService
    ) {

        this.externalProfileAuthService =
                externalProfileAuthService;

        this.jwtService =
                jwtService;
    }

    // =========================================================
    // LOGIN
    // =========================================================

    public LoginResponse login(
            LoginRequest loginRequest,
            String ipCliente
    ) {

        // =====================================================
        // ARMAR REQUEST PARA PROFILE MANAGER
        // =====================================================

        ExternalProfileAuthRequest request =
                new ExternalProfileAuthRequest();

        request.setUserName(
                loginRequest.getUsername()
        );

        request.setPassword(
                loginRequest.getPassword()
        );

        request.setIdInvoker(
                "usuariobanco"
        );

        request.setInvokerAction(
                "validateUser"
        );

        request.setInvokerDateTime(
                new SimpleDateFormat(
                        "yyyy-MM-dd HH:mm:ss"
                ).format(new Date())
        );

        request.setCanal(
                "web"
        );

        request.setIpTransaccion(
                ipCliente
        );

        request.setInvokerLocation(
                "3°27′00″N 76°32′00″O"
        );

        request.setIdAppProcess(
                "banca"
        );

        request.setDirectory(
                "0"
        );

        request.setApplicacionBuscada(
                aplicacionProfile
        );

        request.setValidaAplicacion(
                "2"
        );

        request.setIdentificacion(
                ""
        );

        // =====================================================
        // AUTENTICACIÓN CORPORATIVA REAL
        // =====================================================

        ExternalProfileAuthResponse response =
                externalProfileAuthService
                        .validarUsuario(request);

        /*
         * Esto NO se salta.
         *
         * El usuario y contraseña tienen que ser válidos
         * realmente contra Profile Manager.
         */
        validarRespuesta(response);

        // =====================================================
        // INFORMACIÓN DEL USUARIO
        // =====================================================

        ExternalProfileAuthResponse.ReturnData usuario =
                response
                        .getMensaje()
                        .getValidateUserResponse()
                        .getReturnData();

     // =====================================================
     // ROLES REALES DE BACKLOG HUB
     // =====================================================

     List<String> roles = usuario.getApplications() == null
         ? List.of()
         : usuario.getApplications()
             .stream()
             .filter(Objects::nonNull)

             // Solo la aplicación Backlog Hub
             .filter(app ->
                 app.getName() != null &&
                 app.getName().trim()
                     .equalsIgnoreCase(aplicacionProfile.trim())
             )

             .filter(app -> app.getRoles() != null)
             .flatMap(app -> app.getRoles().stream())
             .filter(Objects::nonNull)
             .map(ExternalProfileAuthResponse.Role::getName)
             .filter(Objects::nonNull)
             .map(String::trim)
             .map(String::toUpperCase)

             // Solo los cinco roles autorizados
             .filter(rol -> List.of(
                 "BACKLOG_HUB_ADMIN",
                 "BACKLOG_HUB_EXPERTO_FUNCIONAL",
                 "BACKLOG_HUB_LIDER",
                 "BACKLOG_HUB_EJECUTIVO",
                 "BACKLOG_HUB_CONSULTA"
             ).contains(rol))

             // Formato Spring Security
             .map(rol -> "ROLE_" + rol)
             .distinct()
             .toList();

     // =====================================================
     // VALIDAR ACCESO A BACKLOG HUB
     // =====================================================

     if (roles.isEmpty()) {
         throw new org.springframework.security.access.AccessDeniedException(
             "El usuario no tiene un perfil autorizado para Backlog Hub"
         );
     }

        // =====================================================
        // USERNAME
        // =====================================================

        String username =
                usuario.getUserId() != null &&
                !usuario.getUserId().isBlank()
                    ? usuario.getUserId()
                    : loginRequest.getUsername();

        // =====================================================
        // GENERAR JWT
        // =====================================================

        String token =
                jwtService.generarToken(
                        username,
                        roles
                );

        // =====================================================
        // RESPUESTA
        // =====================================================

        return new LoginResponse(
                token,
                username,
                "Autenticación exitosa"
        );
    }

    // =========================================================
    // VALIDAR RESPUESTA PROFILE MANAGER
    // =========================================================

    private void validarRespuesta(
            ExternalProfileAuthResponse response
    ) {

        if (
            response == null ||
            response.getMensaje() == null ||
            response
                .getMensaje()
                .getValidateUserResponse() == null ||
            response
                .getMensaje()
                .getValidateUserResponse()
                .getReturnData() == null
        ) {

            throw new RuntimeException(
                "Respuesta inválida del servicio de autenticación"
            );
        }

        String codigo =
                response
                    .getMensaje()
                    .getCodigoMensaje();

        String autorizado =
                response
                    .getMensaje()
                    .getValidateUserResponse()
                    .getReturnData()
                    .getAuthorized();

        /*
         * IMPORTANTE:
         *
         * Aunque simulemos el rol de Backlog Hub,
         * NO simulamos la autenticación.
         *
         * Profile Manager obligatoriamente debe responder:
         *
         * codigoMensaje = 200
         * authorized = true
         */
        if (
            !"200".equals(codigo) ||
            !"true".equalsIgnoreCase(autorizado)
        ) {

            throw new RuntimeException(
                "Usuario o contraseña incorrectos"
            );
        }
    }
}