package cl.boveda.foro.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Bloqueo para publicar que aplica ms-moderacion. hasta = null es permanente. */
@Entity
@Table(name = "restricciones")
@Getter
@Setter
@NoArgsConstructor
public class Restriccion {

    @Id
    @Column(name = "usuario_id")
    private Long usuarioId;

    private LocalDateTime hasta;

    @Column(nullable = false, length = 300)
    private String motivo;

    @Column(name = "fecha_aplicada", nullable = false)
    private LocalDateTime fechaAplicada;

    public boolean vigente(LocalDateTime ahora) {
        return hasta == null || hasta.isAfter(ahora);
    }
}
