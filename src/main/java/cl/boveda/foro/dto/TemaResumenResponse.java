package cl.boveda.foro.dto;

import java.time.LocalDateTime;

import cl.boveda.foro.entity.Visibilidad;

public record TemaResumenResponse(Long id, CategoriaBreve categoria, String titulo, String extracto, Long autorId,
                                  String autorNombre, Long productoId, Visibilidad visibilidad, boolean fijado,
                                  boolean cerrado, Integer cantidadComentarios, LocalDateTime fechaCreacion,
                                  LocalDateTime fechaActividad) {
}
