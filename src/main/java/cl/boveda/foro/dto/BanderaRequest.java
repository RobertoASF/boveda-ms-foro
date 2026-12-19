package cl.boveda.foro.dto;

import jakarta.validation.constraints.NotNull;

public record BanderaRequest(@NotNull(message = "Indica el valor") Boolean valor) {
}
