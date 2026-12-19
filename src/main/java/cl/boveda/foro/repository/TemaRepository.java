package cl.boveda.foro.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import cl.boveda.foro.entity.Tema;

public interface TemaRepository extends JpaRepository<Tema, Long>, JpaSpecificationExecutor<Tema> {

    List<Tema> findByAutorId(Long autorId);

    @Query("select t.categoria.id as categoriaId, count(t) as cantidad from Tema t "
        + "where t.visibilidad = cl.boveda.foro.entity.Visibilidad.VISIBLE group by t.categoria.id")
    List<ConteoCategoria> contarVisiblesPorCategoria();

    interface ConteoCategoria {
        Long getCategoriaId();

        Long getCantidad();
    }
}
