package cl.boveda.foro.soporte;

import java.time.LocalDateTime;

import cl.boveda.foro.entity.Categoria;
import cl.boveda.foro.entity.Comentario;
import cl.boveda.foro.entity.Tema;
import cl.boveda.foro.seguridad.UsuarioToken;

/** Datos sintéticos del foro para las pruebas. */
public final class Datos {

    public static final UsuarioToken AUTOR = new UsuarioToken(10L, "ana.perez", "CLIENTE");
    public static final UsuarioToken OTRO = new UsuarioToken(11L, "otro", "CLIENTE");
    public static final UsuarioToken MODERADOR = new UsuarioToken(2L, "moderador", "MODERADOR");
    public static final UsuarioToken ADMIN = new UsuarioToken(1L, "admin", "ADMIN");

    private Datos() {
    }

    public static Categoria categoria(Long id, String slug) {
        Categoria categoria = new Categoria();
        categoria.setId(id);
        categoria.setNombre("Categoría " + slug);
        categoria.setSlug(slug);
        categoria.setDescripcion("Descripción de " + slug);
        categoria.setOrden(1);
        return categoria;
    }

    public static Tema tema(Long id, Long autorId) {
        Tema tema = new Tema();
        tema.setId(id);
        tema.setCategoria(categoria(1L, "estrategia"));
        tema.setTitulo("Mazo de Primera Era");
        tema.setContenido("Busco consejos para armar un mazo de Primera Era.");
        tema.setAutorId(autorId);
        tema.setAutorNombre("ana.perez");
        tema.setFechaCreacion(LocalDateTime.now());
        tema.setFechaActividad(LocalDateTime.now());
        return tema;
    }

    public static Comentario comentario(Long id, Tema tema, Long autorId) {
        Comentario comentario = new Comentario();
        comentario.setId(id);
        comentario.setTema(tema);
        comentario.setContenido("Prueba con más aliados de bajo costo.");
        comentario.setAutorId(autorId);
        comentario.setAutorNombre("otro");
        comentario.setFechaCreacion(LocalDateTime.now());
        return comentario;
    }
}
