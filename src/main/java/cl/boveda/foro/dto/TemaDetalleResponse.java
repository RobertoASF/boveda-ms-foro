package cl.boveda.foro.dto;

import java.time.LocalDateTime;
import java.util.List;

import cl.boveda.foro.entity.Visibilidad;

public record TemaDetalleResponse(Long id, CategoriaBreve categoria, String titulo, String contenido, Long autorId,
                                  String autorNombre, Long productoId, Visibilidad visibilidad, boolean fijado,
                                  boolean cerrado, Integer cantidadComentarios, LocalDateTime fechaCreacion,
                                  LocalDateTime fechaActividad, List<ComentarioResponse> comentarios) {
}
