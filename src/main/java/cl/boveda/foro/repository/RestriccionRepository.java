package cl.boveda.foro.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.boveda.foro.entity.Restriccion;

public interface RestriccionRepository extends JpaRepository<Restriccion, Long> {
}
