package cl.boveda.foro.dto;

import java.time.LocalDateTime;

public record RestriccionResponse(Long usuarioId, LocalDateTime hasta, String motivo, LocalDateTime fechaAplicada,
                                  int contenidoOcultado) {
}
