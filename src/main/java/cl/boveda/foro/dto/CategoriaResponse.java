package cl.boveda.foro.dto;

public record CategoriaResponse(Long id, String nombre, String slug, String descripcion, String edicionCodigo,
                                Integer orden, boolean activa, long cantidadTemas) {
}
