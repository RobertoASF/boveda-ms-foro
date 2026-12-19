package cl.boveda.foro.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
    String nombre,

    @NotBlank(message = "El identificador es obligatorio")
    @Pattern(regexp = "^[a-z0-9-]{3,60}$", message = "Usa de 3 a 60 minúsculas, números o guiones")
    String slug,

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 300, message = "La descripción admite hasta 300 caracteres")
    String descripcion,

    @Pattern(regexp = "^$|^(PRIMERA_ERA|PRIMER_BLOQUE|IMPERIO)$", message = "La edición no es válida")
    String edicionCodigo,

    @NotNull(message = "El orden es obligatorio")
    @Min(value = 1, message = "El orden mínimo es 1")
    @Max(value = 99, message = "El orden máximo es 99")
    Integer orden,

    Boolean activa) {
}
