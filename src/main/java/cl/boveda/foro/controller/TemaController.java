package cl.boveda.foro.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cl.boveda.foro.comun.RespuestaApi;
import cl.boveda.foro.dto.BanderaRequest;
import cl.boveda.foro.dto.ComentarioRequest;
import cl.boveda.foro.dto.ComentarioResponse;
import cl.boveda.foro.dto.TemaDetalleResponse;
import cl.boveda.foro.dto.TemaRequest;
import cl.boveda.foro.dto.TemaResumenResponse;
import cl.boveda.foro.dto.VisibilidadRequest;
import cl.boveda.foro.seguridad.UsuarioToken;
import cl.boveda.foro.service.ComentarioService;
import cl.boveda.foro.service.TemaService;

@RestController
@RequestMapping("/api/foro/temas")
public class TemaController {

    private final TemaService temas;
    private final ComentarioService comentarios;

    public TemaController(TemaService temas, ComentarioService comentarios) {
        this.temas = temas;
        this.comentarios = comentarios;
    }

    @GetMapping
    public RespuestaApi<List<TemaResumenResponse>> buscar(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) String autor,
            @RequestParam(required = false) Long productoId,
            @RequestParam(defaultValue = "false") boolean incluirOcultos,
            Authentication autenticacion) {
        return RespuestaApi.ok(temas.buscar(categoria, texto, autor, productoId, incluirOcultos, Lector.de(autenticacion)));
    }

    @GetMapping("/{id}")
    public RespuestaApi<TemaDetalleResponse> obtener(@PathVariable Long id, Authentication autenticacion) {
        return RespuestaApi.ok(temas.obtener(id, Lector.de(autenticacion)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaApi<TemaDetalleResponse> crear(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TemaRequest datos) {
        return RespuestaApi.ok("Tema publicado", temas.crear(datos, UsuarioToken.desde(jwt)));
    }

    @PutMapping("/{id}")
    public RespuestaApi<TemaDetalleResponse> editar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                                    @Valid @RequestBody TemaRequest datos) {
        return RespuestaApi.ok("Tema actualizado", temas.editar(id, datos, UsuarioToken.desde(jwt)));
    }

    @DeleteMapping("/{id}")
    public RespuestaApi<Void> eliminar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        temas.eliminar(id, UsuarioToken.desde(jwt));
        return RespuestaApi.ok("Tema eliminado", null);
    }

    @PostMapping("/{id}/comentarios")
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaApi<ComentarioResponse> comentar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                                     @Valid @RequestBody ComentarioRequest datos) {
        return RespuestaApi.ok("Comentario publicado", comentarios.comentar(id, datos, UsuarioToken.desde(jwt)));
    }

    @PatchMapping("/{id}/visibilidad")
    @PreAuthorize("hasAnyRole('MODERADOR', 'ADMIN')")
    public RespuestaApi<TemaResumenResponse> visibilidad(@PathVariable Long id, @Valid @RequestBody VisibilidadRequest datos) {
        return RespuestaApi.ok("Visibilidad actualizada", temas.cambiarVisibilidad(id, datos.visibilidad()));
    }

    @PatchMapping("/{id}/fijar")
    @PreAuthorize("hasAnyRole('MODERADOR', 'ADMIN')")
    public RespuestaApi<TemaResumenResponse> fijar(@PathVariable Long id, @Valid @RequestBody BanderaRequest datos) {
        return RespuestaApi.ok(datos.valor() ? "Tema fijado" : "Tema desfijado", temas.fijar(id, datos.valor()));
    }

    @PatchMapping("/{id}/cerrar")
    @PreAuthorize("hasAnyRole('MODERADOR', 'ADMIN')")
    public RespuestaApi<TemaResumenResponse> cerrar(@PathVariable Long id, @Valid @RequestBody BanderaRequest datos) {
        return RespuestaApi.ok(datos.valor() ? "Tema cerrado" : "Tema reabierto", temas.cerrar(id, datos.valor()));
    }
}
