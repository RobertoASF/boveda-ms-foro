package cl.boveda.foro.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.boveda.foro.comun.ReglaNegocioException;
import cl.boveda.foro.dto.RestriccionRequest;
import cl.boveda.foro.dto.RestriccionResponse;
import cl.boveda.foro.entity.Comentario;
import cl.boveda.foro.entity.Restriccion;
import cl.boveda.foro.entity.Tema;
import cl.boveda.foro.entity.Visibilidad;
import cl.boveda.foro.repository.ComentarioRepository;
import cl.boveda.foro.repository.RestriccionRepository;
import cl.boveda.foro.repository.TemaRepository;

@Service
public class RestriccionService {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final RestriccionRepository restricciones;
    private final TemaRepository temas;
    private final ComentarioRepository comentarios;

    public RestriccionService(RestriccionRepository restricciones, TemaRepository temas, ComentarioRepository comentarios) {
        this.restricciones = restricciones;
        this.temas = temas;
        this.comentarios = comentarios;
    }

    /** Se llama antes de publicar o editar: un usuario sancionado puede leer, pero no escribir. */
    @Transactional(readOnly = true)
    public void exigirPuedePublicar(Long usuarioId) {
        restricciones.findById(usuarioId)
            .filter(restriccion -> restriccion.vigente(LocalDateTime.now()))
            .ifPresent(restriccion -> {
                String plazo = restriccion.getHasta() == null
                    ? "de forma permanente"
                    : "hasta el " + restriccion.getHasta().format(FORMATO);
                throw new ReglaNegocioException("Tu cuenta no puede publicar " + plazo + ". Motivo: "
                    + restriccion.getMotivo(), HttpStatus.FORBIDDEN);
            });
    }

    @Transactional
    public RestriccionResponse aplicar(Long usuarioId, RestriccionRequest datos) {
        if (datos.hasta() != null && !datos.hasta().isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException("La fecha de término debe ser futura");
        }
        Restriccion restriccion = restricciones.findById(usuarioId).orElseGet(Restriccion::new);
        restriccion.setUsuarioId(usuarioId);
        restriccion.setHasta(datos.hasta());
        restriccion.setMotivo(datos.motivo().trim());
        restriccion.setFechaAplicada(LocalDateTime.now());
        restricciones.save(restriccion);
        int ocultos = Boolean.TRUE.equals(datos.ocultarContenido()) ? ocultarContenidoDe(usuarioId) : 0;
        return new RestriccionResponse(usuarioId, restriccion.getHasta(), restriccion.getMotivo(),
            restriccion.getFechaAplicada(), ocultos);
    }

    @Transactional
    public void levantar(Long usuarioId) {
        restricciones.deleteById(usuarioId);
    }

    private int ocultarContenidoDe(Long usuarioId) {
        List<Tema> susTemas = temas.findByAutorId(usuarioId);
        susTemas.forEach(tema -> tema.setVisibilidad(Visibilidad.OCULTO));
        List<Comentario> susComentarios = comentarios.findByAutorId(usuarioId);
        Set<Tema> afectados = new HashSet<>();
        susComentarios.forEach(comentario -> {
            comentario.setVisibilidad(Visibilidad.OCULTO);
            afectados.add(comentario.getTema());
        });
        comentarios.flush();
        afectados.forEach(tema -> tema.setCantidadComentarios(
            (int) comentarios.countByTemaAndVisibilidad(tema, Visibilidad.VISIBLE)));
        return susTemas.size() + susComentarios.size();
    }
}
