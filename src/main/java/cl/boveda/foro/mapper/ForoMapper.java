package cl.boveda.foro.mapper;

import java.util.List;

import cl.boveda.foro.dto.CategoriaBreve;
import cl.boveda.foro.dto.CategoriaResponse;
import cl.boveda.foro.dto.ComentarioResponse;
import cl.boveda.foro.dto.TemaDetalleResponse;
import cl.boveda.foro.dto.TemaResumenResponse;
import cl.boveda.foro.entity.Categoria;
import cl.boveda.foro.entity.Comentario;
import cl.boveda.foro.entity.Tema;

public final class ForoMapper {

    static final int LARGO_EXTRACTO = 180;

    private ForoMapper() {
    }

    public static CategoriaResponse aRespuesta(Categoria categoria, long cantidadTemas) {
        return new CategoriaResponse(categoria.getId(), categoria.getNombre(), categoria.getSlug(),
            categoria.getDescripcion(), categoria.getEdicionCodigo(), categoria.getOrden(), categoria.isActiva(), cantidadTemas);
    }

    public static CategoriaBreve breve(Categoria categoria) {
        return new CategoriaBreve(categoria.getId(), categoria.getNombre(), categoria.getSlug());
    }

    public static TemaResumenResponse resumen(Tema tema) {
        return new TemaResumenResponse(tema.getId(), breve(tema.getCategoria()), tema.getTitulo(),
            extracto(tema.getContenido()), tema.getAutorId(), tema.getAutorNombre(), tema.getProductoId(),
            tema.getVisibilidad(), tema.isFijado(), tema.isCerrado(), tema.getCantidadComentarios(),
            tema.getFechaCreacion(), tema.getFechaActividad());
    }

    public static TemaDetalleResponse detalle(Tema tema, List<Comentario> comentarios) {
        return new TemaDetalleResponse(tema.getId(), breve(tema.getCategoria()), tema.getTitulo(), tema.getContenido(),
            tema.getAutorId(), tema.getAutorNombre(), tema.getProductoId(), tema.getVisibilidad(), tema.isFijado(),
            tema.isCerrado(), tema.getCantidadComentarios(), tema.getFechaCreacion(), tema.getFechaActividad(),
            comentarios.stream().map(ForoMapper::aRespuesta).toList());
    }

    public static ComentarioResponse aRespuesta(Comentario comentario) {
        return new ComentarioResponse(comentario.getId(), comentario.getTema().getId(), comentario.getContenido(),
            comentario.getAutorId(), comentario.getAutorNombre(), comentario.getVisibilidad(),
            comentario.getFechaCreacion(), comentario.getFechaEdicion());
    }

    public static String extracto(String contenido) {
        String limpio = contenido.strip().replaceAll("\\s+", " ");
        return limpio.length() <= LARGO_EXTRACTO ? limpio : limpio.substring(0, LARGO_EXTRACTO - 1).strip() + "…";
    }
}
