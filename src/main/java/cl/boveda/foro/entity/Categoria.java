package cl.boveda.foro.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "categorias")
@Getter
@Setter
@NoArgsConstructor
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String nombre;

    @Column(nullable = false, unique = true, length = 60)
    private String slug;

    @Column(nullable = false, length = 300)
    private String descripcion;

    /** Edición del catálogo asociada, si la categoría trata de una edición. */
    @Column(name = "edicion_codigo", length = 30)
    private String edicionCodigo;

    @Column(nullable = false)
    private Integer orden;

    @Column(nullable = false)
    private boolean activa = true;
}
