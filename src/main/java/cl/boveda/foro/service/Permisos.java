package cl.boveda.foro.service;

import org.springframework.http.HttpStatus;

import cl.boveda.foro.comun.ReglaNegocioException;
import cl.boveda.foro.seguridad.UsuarioToken;

/** Reglas de quién puede hacer qué en el foro. El lector es null cuando no hay sesión. */
final class Permisos {

    static final String MODERADOR = "MODERADOR";
    static final String ADMIN = "ADMIN";

    private Permisos() {
    }

    static boolean modera(UsuarioToken lector) {
        return lector != null && lector.tieneRol(MODERADOR, ADMIN);
    }

    static boolean esAdmin(UsuarioToken lector) {
        return lector != null && lector.tieneRol(ADMIN);
    }

    static void exigirAutor(UsuarioToken usuario, Long autorId, String accion) {
        if (!usuario.id().equals(autorId)) {
            throw new ReglaNegocioException("Solo el autor puede " + accion, HttpStatus.FORBIDDEN);
        }
    }

    static void exigirAutorOAdmin(UsuarioToken usuario, Long autorId, String accion) {
        if (!usuario.id().equals(autorId) && !esAdmin(usuario)) {
            throw new ReglaNegocioException("Solo el autor o un administrador puede " + accion, HttpStatus.FORBIDDEN);
        }
    }
}
