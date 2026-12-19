package cl.boveda.foro.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.boveda.foro.comun.RecursoNoEncontradoException;
import cl.boveda.foro.comun.ReglaNegocioException;
import cl.boveda.foro.dto.TemaDetalleResponse;
import cl.boveda.foro.dto.TemaRequest;
import cl.boveda.foro.dto.TemaResumenResponse;
import cl.boveda.foro.entity.Categoria;
import cl.boveda.foro.entity.Comentario;
import cl.boveda.foro.entity.Tema;
import cl.boveda.foro.entity.Visibilidad;
import cl.boveda.foro.mapper.ForoMapper;
import cl.boveda.foro.repository.CategoriaRepository;
import cl.boveda.foro.repository.ComentarioRepository;
import cl.boveda.foro.repository.FiltroTemas;
import cl.boveda.foro.repository.TemaRepository;
import cl.boveda.foro.seguridad.UsuarioToken;

@Service
public class TemaService {

    private static final Sort ORDEN_FORO = Sort.by(Sort.Order.desc("fijado"), Sort.Order.desc("fechaActividad"));

    private final TemaRepository temas;
    private final ComentarioRepository comentarios;
    private final CategoriaRepository categorias;
    private final RestriccionService restricciones;

    public TemaService(TemaRepository temas, ComentarioRepository comentarios, CategoriaRepository categorias,
                       RestriccionService restricciones) {
        this.temas = temas;
        this.comentarios = comentarios;
        this.categorias = categorias;
        this.restricciones = restricciones;
    }

    /** Los temas ocultos solo aparecen si quien busca es moderador y los pide. */
    @Transactional(readOnly = true)
    public List<TemaResumenResponse> buscar(String categoria, String texto, String autor, Long productoId,
                                            boolean incluirOcultos, UsuarioToken lector) {
        boolean verOcultos = incluirOcultos && Permisos.modera(lector);
        return temas.findAll(FiltroTemas.con(categoria, texto, autor, productoId, verOcultos), ORDEN_FORO).stream()
            .map(ForoMapper::resumen)
            .toList();
    }

    @Transactional(readOnly = true)
    public TemaDetalleResponse obtener(Long id, UsuarioToken lector) {
        Tema tema = buscarVisible(id, lector);
        List<Comentario> lista = Permisos.modera(lector)
            ? comentarios.findByTemaOrderByIdAsc(tema)
            : comentarios.findByTemaAndVisibilidadOrderByIdAsc(tema, Visibilidad.VISIBLE);
        return ForoMapper.detalle(tema, lista);
    }

    @Transactional
    public TemaDetalleResponse crear(TemaRequest datos, UsuarioToken autor) {
        restricciones.exigirPuedePublicar(autor.id());
        Tema tema = new Tema();
        tema.setCategoria(categoriaActiva(datos.categoriaId()));
        tema.setTitulo(datos.titulo().trim());
        tema.setContenido(datos.contenido().trim());
        tema.setProductoId(datos.productoId());
        tema.setAutorId(autor.id());
        tema.setAutorNombre(autor.nombre());
        return ForoMapper.detalle(temas.save(tema), List.of());
    }

    @Transactional
    public TemaDetalleResponse editar(Long id, TemaRequest datos, UsuarioToken autor) {
        Tema tema = buscar(id);
        Permisos.exigirAutor(autor, tema.getAutorId(), "editar el tema");
        restricciones.exigirPuedePublicar(autor.id());
        if (!tema.visible() || tema.isCerrado()) {
            throw new ReglaNegocioException("El tema está cerrado u oculto y no se puede editar", HttpStatus.CONFLICT);
        }
        tema.setCategoria(categoriaActiva(datos.categoriaId()));
        tema.setTitulo(datos.titulo().trim());
        tema.setContenido(datos.contenido().trim());
        tema.setProductoId(datos.productoId());
        return ForoMapper.detalle(tema, comentarios.findByTemaAndVisibilidadOrderByIdAsc(tema, Visibilidad.VISIBLE));
    }

    @Transactional
    public void eliminar(Long id, UsuarioToken usuario) {
        Tema tema = buscar(id);
        Permisos.exigirAutorOAdmin(usuario, tema.getAutorId(), "eliminar el tema");
        comentarios.deleteByTema(tema);
        temas.delete(tema);
    }

    @Transactional
    public TemaResumenResponse cambiarVisibilidad(Long id, Visibilidad visibilidad) {
        Tema tema = buscar(id);
        tema.setVisibilidad(visibilidad);
        return ForoMapper.resumen(tema);
    }

    @Transactional
    public TemaResumenResponse fijar(Long id, boolean fijado) {
        Tema tema = buscar(id);
        tema.setFijado(fijado);
        return ForoMapper.resumen(tema);
    }

    @Transactional
    public TemaResumenResponse cerrar(Long id, boolean cerrado) {
        Tema tema = buscar(id);
        tema.setCerrado(cerrado);
        tema.setFechaActividad(LocalDateTime.now());
        return ForoMapper.resumen(tema);
    }

    Tema buscarVisible(Long id, UsuarioToken lector) {
        Tema tema = buscar(id);
        if (!tema.visible() && !Permisos.modera(lector)) {
            throw new RecursoNoEncontradoException("Tema", id);
        }
        return tema;
    }

    Tema buscar(Long id) {
        return temas.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Tema", id));
    }

    private Categoria categoriaActiva(Long id) {
        return categorias.findById(id)
            .filter(Categoria::isActiva)
            .orElseThrow(() -> new ReglaNegocioException("La categoría no existe o no está activa"));
    }
}
