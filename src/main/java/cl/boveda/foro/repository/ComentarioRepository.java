package cl.boveda.foro.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.boveda.foro.entity.Comentario;
import cl.boveda.foro.entity.Tema;
import cl.boveda.foro.entity.Visibilidad;

public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    List<Comentario> findByTemaOrderByIdAsc(Tema tema);

    List<Comentario> findByTemaAndVisibilidadOrderByIdAsc(Tema tema, Visibilidad visibilidad);

    long countByTemaAndVisibilidad(Tema tema, Visibilidad visibilidad);

    List<Comentario> findByAutorId(Long autorId);

    void deleteByTema(Tema tema);
}
