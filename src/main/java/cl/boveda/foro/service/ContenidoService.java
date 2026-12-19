package cl.boveda.foro.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.boveda.foro.comun.RecursoNoEncontradoException;
import cl.boveda.foro.dto.ContenidoResponse;
import cl.boveda.foro.entity.Comentario;
import cl.boveda.foro.entity.Tema;
import cl.boveda.foro.entity.TipoContenido;
import cl.boveda.foro.entity.Visibilidad;
import cl.boveda.foro.mapper.ForoMapper;
import cl.boveda.foro.repository.ComentarioRepository;

/** Vista común de temas y comentarios para ms-moderacion. */
@Service
public class ContenidoService {

    private final TemaService temas;
    private final ComentarioService comentariosServicio;
    private final ComentarioRepository comentarios;

    public ContenidoService(TemaService temas, ComentarioService comentariosServicio, ComentarioRepository comentarios) {
        this.temas = temas;
        this.comentariosServicio = comentariosServicio;
        this.comentarios = comentarios;
    }

    @Transactional(readOnly = true)
    public ContenidoResponse obtener(TipoContenido tipo, Long id) {
        if (tipo == TipoContenido.TEMA) {
            return deTema(temas.buscar(id));
        }
        return deComentario(buscarComentario(id));
    }

    @Transactional
    public ContenidoResponse cambiarVisibilidad(TipoContenido tipo, Long id, Visibilidad visibilidad) {
        if (tipo == TipoContenido.TEMA) {
            temas.cambiarVisibilidad(id, visibilidad);
            return deTema(temas.buscar(id));
        }
        comentariosServicio.cambiarVisibilidad(id, visibilidad);
        return deComentario(buscarComentario(id));
    }

    private Comentario buscarComentario(Long id) {
        return comentarios.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Comentario", id));
    }

    private static ContenidoResponse deTema(Tema tema) {
        return new ContenidoResponse(TipoContenido.TEMA, tema.getId(), tema.getId(), tema.getTitulo(),
            ForoMapper.extracto(tema.getContenido()), tema.getAutorId(), tema.getAutorNombre(), tema.getVisibilidad());
    }

    private static ContenidoResponse deComentario(Comentario comentario) {
        Tema tema = comentario.getTema();
        return new ContenidoResponse(TipoContenido.COMENTARIO, comentario.getId(), tema.getId(), tema.getTitulo(),
            ForoMapper.extracto(comentario.getContenido()), comentario.getAutorId(), comentario.getAutorNombre(),
            comentario.getVisibilidad());
    }
}
