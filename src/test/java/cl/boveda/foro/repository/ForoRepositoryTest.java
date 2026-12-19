package cl.boveda.foro.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import cl.boveda.foro.entity.Categoria;
import cl.boveda.foro.entity.Comentario;
import cl.boveda.foro.entity.Tema;
import cl.boveda.foro.entity.Visibilidad;
import cl.boveda.foro.soporte.Datos;

@DataJpaTest
@ActiveProfiles("test")
class ForoRepositoryTest {

    @Autowired
    private CategoriaRepository categorias;
    @Autowired
    private TemaRepository temas;
    @Autowired
    private ComentarioRepository comentarios;

    private Categoria estrategia;
    private Tema visible;

    @BeforeEach
    void preparar() {
        estrategia = categorias.save(Datos.categoria(null, "estrategia"));
        Categoria cerrada = Datos.categoria(null, "archivo");
        cerrada.setActiva(false);
        cerrada.setOrden(2);
        categorias.save(cerrada);

        visible = guardarTema("Mazo de Ragnarok", "Consejos para el mazo de Ragnarok", 10L, 5L, Visibilidad.VISIBLE);
        guardarTema("Intercambio de cartas", "Cambio Dragón Dorado", 11L, null, Visibilidad.VISIBLE);
        guardarTema("Spam", "Compra en otro sitio", 12L, null, Visibilidad.OCULTO);

        Comentario comentario = Datos.comentario(null, visible, 11L);
        comentarios.save(comentario);
        Comentario oculto = Datos.comentario(null, visible, 12L);
        oculto.setVisibilidad(Visibilidad.OCULTO);
        comentarios.save(oculto);
    }

    private Tema guardarTema(String titulo, String contenido, Long autorId, Long productoId, Visibilidad visibilidad) {
        Tema tema = Datos.tema(null, autorId);
        tema.setCategoria(estrategia);
        tema.setTitulo(titulo);
        tema.setContenido(contenido);
        tema.setAutorNombre("autor" + autorId);
        tema.setProductoId(productoId);
        tema.setVisibilidad(visibilidad);
        tema.setFechaCreacion(null);
        tema.setFechaActividad(null);
        return temas.save(tema);
    }

    private List<Tema> buscar(String categoria, String texto, String autor, Long productoId, boolean ocultos) {
        return temas.findAll(FiltroTemas.con(categoria, texto, autor, productoId, ocultos), Sort.by("id"));
    }

    @Test
    void ordenaCategoriasYFiltraActivas() {
        assertThat(categorias.findByActivaTrueOrderByOrdenAsc()).extracting(Categoria::getSlug).containsExactly("estrategia");
        assertThat(categorias.findAllByOrderByOrdenAsc()).hasSize(2);
        assertThat(categorias.existsBySlugAndIdNot("estrategia", estrategia.getId())).isFalse();
        assertThat(categorias.findBySlug("archivo")).isPresent();
    }

    @Test
    void laBusquedaOcultaLoModeradoSalvoQueSePida() {
        assertThat(buscar(null, null, null, null, false)).hasSize(2);
        assertThat(buscar(null, null, null, null, true)).hasSize(3);
    }

    @Test
    void buscaPorTextoAutorProductoYCategoria() {
        assertThat(buscar(null, "RAGNAROK", null, null, false)).extracting(Tema::getTitulo).containsExactly("Mazo de Ragnarok");
        assertThat(buscar(null, "dragón", null, null, false)).hasSize(1);
        assertThat(buscar(null, null, "AUTOR11", null, false)).hasSize(1);
        assertThat(buscar(null, null, null, 5L, false)).hasSize(1);
        assertThat(buscar("estrategia", " ", " ", null, false)).hasSize(2);
        assertThat(buscar("archivo", null, null, null, false)).isEmpty();
    }

    @Test
    void cuentaTemasYComentariosVisibles() {
        assertThat(temas.contarVisiblesPorCategoria()).singleElement().satisfies(fila -> {
            assertThat(fila.getCategoriaId()).isEqualTo(estrategia.getId());
            assertThat(fila.getCantidad()).isEqualTo(2);
        });
        assertThat(comentarios.countByTemaAndVisibilidad(visible, Visibilidad.VISIBLE)).isEqualTo(1);
        assertThat(comentarios.findByTemaOrderByIdAsc(visible)).hasSize(2);
        assertThat(comentarios.findByAutorId(12L)).hasSize(1);
        assertThat(temas.findByAutorId(10L)).hasSize(1);
    }

    @Test
    void asignaFechasAlGuardar() {
        assertThat(visible.getFechaCreacion()).isNotNull();
        assertThat(visible.getFechaActividad()).isNotNull();
        assertThat(comentarios.findByTemaOrderByIdAsc(visible).getFirst().getFechaCreacion()).isNotNull();
    }
}
