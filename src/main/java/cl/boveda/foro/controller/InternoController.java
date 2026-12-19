package cl.boveda.foro.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.boveda.foro.comun.ReglaNegocioException;
import cl.boveda.foro.comun.RespuestaApi;
import cl.boveda.foro.dto.ContenidoResponse;
import cl.boveda.foro.dto.RestriccionRequest;
import cl.boveda.foro.dto.RestriccionResponse;
import cl.boveda.foro.dto.VisibilidadRequest;
import cl.boveda.foro.entity.TipoContenido;
import cl.boveda.foro.service.ContenidoService;
import cl.boveda.foro.service.RestriccionService;

/**
 * Endpoints que solo llama ms-moderacion dentro de la red de Docker. El gateway no publica
 * /interno y cada llamada debe traer la clave compartida en X-Clave-Interna.
 */
@RestController
@RequestMapping("/interno/foro")
public class InternoController {

    public static final String CABECERA = "X-Clave-Interna";

    private final ContenidoService contenido;
    private final RestriccionService restricciones;
    private final byte[] claveInterna;

    public InternoController(ContenidoService contenido, RestriccionService restricciones,
                             @Value("${servicio.clave-interna}") String claveInterna) {
        this.contenido = contenido;
        this.restricciones = restricciones;
        this.claveInterna = claveInterna.getBytes(StandardCharsets.UTF_8);
    }

    @GetMapping("/contenido/{tipo}/{id}")
    public RespuestaApi<ContenidoResponse> obtener(@RequestHeader(value = CABECERA, required = false) String clave,
                                                   @PathVariable TipoContenido tipo, @PathVariable Long id) {
        validarClave(clave);
        return RespuestaApi.ok(contenido.obtener(tipo, id));
    }

    @PatchMapping("/contenido/{tipo}/{id}/visibilidad")
    public RespuestaApi<ContenidoResponse> visibilidad(@RequestHeader(value = CABECERA, required = false) String clave,
                                                       @PathVariable TipoContenido tipo, @PathVariable Long id,
                                                       @Valid @RequestBody VisibilidadRequest datos) {
        validarClave(clave);
        return RespuestaApi.ok("Visibilidad actualizada", contenido.cambiarVisibilidad(tipo, id, datos.visibilidad()));
    }

    @PutMapping("/restricciones/{usuarioId}")
    public RespuestaApi<RestriccionResponse> restringir(@RequestHeader(value = CABECERA, required = false) String clave,
                                                        @PathVariable Long usuarioId,
                                                        @Valid @RequestBody RestriccionRequest datos) {
        validarClave(clave);
        return RespuestaApi.ok("Restricción aplicada", restricciones.aplicar(usuarioId, datos));
    }

    @DeleteMapping("/restricciones/{usuarioId}")
    public RespuestaApi<Void> levantar(@RequestHeader(value = CABECERA, required = false) String clave,
                                       @PathVariable Long usuarioId) {
        validarClave(clave);
        restricciones.levantar(usuarioId);
        return RespuestaApi.ok("Restricción levantada", null);
    }

    private void validarClave(String clave) {
        if (clave == null || !MessageDigest.isEqual(claveInterna, clave.getBytes(StandardCharsets.UTF_8))) {
            throw new ReglaNegocioException("Clave interna inválida", HttpStatus.FORBIDDEN);
        }
    }
}
