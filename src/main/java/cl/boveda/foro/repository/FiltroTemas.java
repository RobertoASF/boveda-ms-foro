package cl.boveda.foro.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;

import cl.boveda.foro.entity.Tema;
import cl.boveda.foro.entity.Visibilidad;

/** Búsqueda de temas: solo agrega las condiciones de los filtros recibidos. */
public final class FiltroTemas {

    private FiltroTemas() {
    }

    public static Specification<Tema> con(String categoria, String texto, String autor, Long productoId,
                                          boolean incluirOcultos) {
        return (raiz, consulta, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();
            if (!incluirOcultos) {
                condiciones.add(cb.equal(raiz.get("visibilidad"), Visibilidad.VISIBLE));
            }
            if (categoria != null && !categoria.isBlank()) {
                condiciones.add(cb.equal(raiz.get("categoria").get("slug"), categoria));
            }
            if (texto != null && !texto.isBlank()) {
                String patron = "%" + texto.trim().toLowerCase(Locale.ROOT) + "%";
                condiciones.add(cb.or(
                    cb.like(cb.lower(raiz.get("titulo")), patron),
                    cb.like(cb.lower(raiz.get("contenido")), patron)));
            }
            if (autor != null && !autor.isBlank()) {
                condiciones.add(cb.equal(cb.lower(raiz.get("autorNombre")), autor.trim().toLowerCase(Locale.ROOT)));
            }
            if (productoId != null) {
                condiciones.add(cb.equal(raiz.get("productoId"), productoId));
            }
            return cb.and(condiciones.toArray(Predicate[]::new));
        };
    }
}
