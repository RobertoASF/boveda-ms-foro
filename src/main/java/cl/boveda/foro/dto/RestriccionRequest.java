package cl.boveda.foro.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** hasta = null bloquea de forma permanente. */
public record RestriccionRequest(
    LocalDateTime hasta,

    @NotBlank(message = "El motivo es obligatorio")
    @Size(max = 300, message = "El motivo admite hasta 300 caracteres")
    String motivo,

    Boolean ocultarContenido) {
}
