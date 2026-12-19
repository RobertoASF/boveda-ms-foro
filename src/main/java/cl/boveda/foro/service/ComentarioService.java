package cl.boveda.foro.service;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.boveda.foro.comun.RecursoNoEncontradoException;
import cl.boveda.foro.comun.ReglaNegocioException;
import cl.boveda.foro.dto.ComentarioRequest;
import cl.boveda.foro.dto.ComentarioResponse;
import cl.boveda.foro.entity.Comentario;
import cl.boveda.foro.entity.Tema;
import cl.boveda.foro.entity.Visibilidad;
import cl.boveda.foro.mapper.ForoMapper;
import cl.boveda.foro.repository.ComentarioRepository;
import cl.boveda.foro.seguridad.UsuarioToken;

@Service
public class ComentarioService {

    private final ComentarioRepository comentarios;
    private final TemaService temas;
    private final RestriccionService restricciones;

    public ComentarioService(ComentarioRepository comentarios, TemaService temas, RestriccionService restricciones) {
        this.comentarios = comentarios;
        this.temas = temas;
        this.restricciones = restricciones;
    }

    @Transactional(readOnly = true)
    public ComentarioResponse obtener(Long id, UsuarioToken lector) {
        Comentario comentario = buscar(id);
        if (!comentario.visible() && !Permisos.modera(lector)) {
            throw new RecursoNoEncontradoException("Comentario", id);
        }
        return ForoMapper.aRespuesta(comentario);
    }

    @Transactional
    public ComentarioResponse comentar(Long temaId, ComentarioRequest datos, UsuarioToken autor) {
        restricciones.exigirPuedePublicar(autor.id());
        Tema tema = temas.buscarVisible(temaId, autor);
        if (!tema.visible() || tema.isCerrado()) {
            throw new ReglaNegocioException("El tema no admite comentarios nuevos", HttpStatus.CONFLICT);
        }
        Comentario comentario = new Comentario();
        comentario.setTema(tema);
        comentario.setContenido(datos.contenido().trim());
        comentario.setAutorId(autor.id());
        comentario.setAutorNombre(autor.nombre());
        Comentario guardado = comentarios.save(comentario);
        tema.setFechaActividad(LocalDateTime.now());
        recontar(tema);
        return ForoMapper.aRespuesta(guardado);
    }

    @Transactional
    public ComentarioResponse editar(Long id, ComentarioRequest datos, UsuarioToken autor) {
        Comentario comentario = buscar(id);
        Permisos.exigirAutor(autor, comentario.getAutorId(), "editar el comentario");
        restricciones.exigirPuedePublicar(autor.id());
        if (!comentario.visible()) {
            throw new ReglaNegocioException("El comentario fue ocultado por moderación", HttpStatus.CONFLICT);
        }
        comentario.setContenido(datos.contenido().trim());
        comentario.setFechaEdicion(LocalDateTime.now());
        return ForoMapper.aRespuesta(comentario);
    }

    @Transactional
    public void eliminar(Long id, UsuarioToken usuario) {
        Comentario comentario = buscar(id);
        Permisos.exigirAutorOAdmin(usuario, comentario.getAutorId(), "eliminar el comentario");
        Tema tema = comentario.getTema();
        comentarios.delete(comentario);
        comentarios.flush();
        recontar(tema);
    }

    @Transactional
    public ComentarioResponse cambiarVisibilidad(Long id, Visibilidad visibilidad) {
        Comentario comentario = buscar(id);
        comentario.setVisibilidad(visibilidad);
        comentarios.flush();
        recontar(comentario.getTema());
        return ForoMapper.aRespuesta(comentario);
    }

    private void recontar(Tema tema) {
        tema.setCantidadComentarios((int) comentarios.countByTemaAndVisibilidad(tema, Visibilidad.VISIBLE));
    }

    private Comentario buscar(Long id) {
        return comentarios.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Comentario", id));
    }
}
