package cl.boveda.foro.dto;

import cl.boveda.foro.entity.TipoContenido;
import cl.boveda.foro.entity.Visibilidad;

/** Datos de un tema o comentario que necesita ms-moderacion para revisar un reporte. */
public record ContenidoResponse(TipoContenido tipo, Long id, Long temaId, String titulo, String extracto,
                                Long autorId, String autorNombre, Visibilidad visibilidad) {
}
