package cl.boveda.foro.controller;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.boveda.foro.comun.RespuestaApi;
import cl.boveda.foro.dto.ComentarioRequest;
import cl.boveda.foro.dto.ComentarioResponse;
import cl.boveda.foro.dto.VisibilidadRequest;
import cl.boveda.foro.seguridad.UsuarioToken;
import cl.boveda.foro.service.ComentarioService;

@RestController
@RequestMapping("/api/foro/comentarios")
public class ComentarioController {

    private final ComentarioService servicio;

    public ComentarioController(ComentarioService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/{id}")
    public RespuestaApi<ComentarioResponse> obtener(@PathVariable Long id, Authentication autenticacion) {
        return RespuestaApi.ok(servicio.obtener(id, Lector.de(autenticacion)));
    }

    @PutMapping("/{id}")
    public RespuestaApi<ComentarioResponse> editar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                                   @Valid @RequestBody ComentarioRequest datos) {
        return RespuestaApi.ok("Comentario actualizado", servicio.editar(id, datos, UsuarioToken.desde(jwt)));
    }

    @DeleteMapping("/{id}")
    public RespuestaApi<Void> eliminar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        servicio.eliminar(id, UsuarioToken.desde(jwt));
        return RespuestaApi.ok("Comentario eliminado", null);
    }

    @PatchMapping("/{id}/visibilidad")
    @PreAuthorize("hasAnyRole('MODERADOR', 'ADMIN')")
    public RespuestaApi<ComentarioResponse> visibilidad(@PathVariable Long id, @Valid @RequestBody VisibilidadRequest datos) {
        return RespuestaApi.ok("Visibilidad actualizada", servicio.cambiarVisibilidad(id, datos.visibilidad()));
    }
}
