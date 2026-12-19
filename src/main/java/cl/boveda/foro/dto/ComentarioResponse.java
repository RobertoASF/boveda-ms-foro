package cl.boveda.foro.dto;

import java.time.LocalDateTime;

import cl.boveda.foro.entity.Visibilidad;

public record ComentarioResponse(Long id, Long temaId, String contenido, Long autorId, String autorNombre,
                                 Visibilidad visibilidad, LocalDateTime fechaCreacion, LocalDateTime fechaEdicion) {
}
