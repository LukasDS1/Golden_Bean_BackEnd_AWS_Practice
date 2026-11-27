package com.github.login_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.github.login_service.request.LoginRequest;
import com.github.login_service.DTO.ExternalUserDTO;
import com.github.login_service.exception.AuthException;
import com.github.login_service.request.AuthResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LoginService {

    // Mismo mensaje para "usuario inexistente" y "contraseña incorrecta":
    // no se revela cuál de las dos falló.
    private static final String INVALID_CREDENTIALS = "Usuario o contraseña incorrectos";

    private final RestTemplate restTemplate;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Local: http://localhost:8082. En AWS: variable REGISTER_SERVICE_URL.
    @Value("${app.register-service.url:http://localhost:8082}")
    private String registerServiceUrl;

    public AuthResponse login(LoginRequest request) {

        if (request == null || isBlank(request.getUsername()) || isBlank(request.getPassword())) {
            throw new AuthException(HttpStatus.BAD_REQUEST, "Debes ingresar usuario y contraseña");
        }

        ExternalUserDTO externalUser = fetchUser(request.getUsername().trim());

        if (externalUser == null
                || !passwordEncoder.matches(request.getPassword(), externalUser.getPassword())) {
            throw new AuthException(HttpStatus.UNAUTHORIZED, INVALID_CREDENTIALS);
        }

        String token = jwtService.generateToken(
                externalUser.getUsername(),
                externalUser.getRole(),
                externalUser.getEmail()
        );

        return AuthResponse.builder()
                .token(token)
                .build();
    }

    /** Pide el usuario a register-service. Devuelve null si no existe (404). */
    private ExternalUserDTO fetchUser(String username) {
        try {
            return restTemplate.getForObject(
                    registerServiceUrl + "/api-v1/register/{username}",
                    ExternalUserDTO.class,
                    username
            );
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        } catch (ResourceAccessException e) {
            throw new AuthException(HttpStatus.SERVICE_UNAVAILABLE,
                    "El servicio de usuarios no está disponible. Intenta nuevamente en unos instantes.");
        } catch (RestClientException e) {
            throw new AuthException(HttpStatus.BAD_GATEWAY, "No se pudo verificar el usuario");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
