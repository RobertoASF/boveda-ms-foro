package cl.boveda.foro.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;

import cl.boveda.foro.seguridad.UsuarioToken;

/** Obtiene el usuario del token en rutas públicas, donde la sesión es opcional. */
final class Lector {

    private Lector() {
    }

    static UsuarioToken de(Authentication autenticacion) {
        if (autenticacion != null && autenticacion.getPrincipal() instanceof Jwt jwt) {
            return UsuarioToken.desde(jwt);
        }
        return null;
    }
}
