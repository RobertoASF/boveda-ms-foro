package cl.boveda.foro.dto;

import jakarta.validation.constraints.NotNull;

import cl.boveda.foro.entity.Visibilidad;

public record VisibilidadRequest(@NotNull(message = "Indica la visibilidad") Visibilidad visibilidad) {
}
