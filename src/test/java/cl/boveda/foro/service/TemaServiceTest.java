package cl.boveda.foro.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;

import cl.boveda.foro.comun.RecursoNoEncontradoException;
import cl.boveda.foro.comun.ReglaNegocioException;
import cl.boveda.foro.dto.TemaRequest;
import cl.boveda.foro.entity.Categoria;
import cl.boveda.foro.entity.Tema;
import cl.boveda.foro.entity.Visibilidad;
import cl.boveda.foro.repository.CategoriaRepository;
import cl.boveda.foro.repository.ComentarioRepository;
import cl.boveda.foro.repository.TemaRepository;
import cl.boveda.foro.soporte.Datos;

@ExtendWith(MockitoExtension.class)
class TemaServiceTest {

    private static final TemaRequest DATOS = new TemaRequest(1L, " Mazo de Imperio ", " ¿Qué cartas usar contra aliados? ", 15L);

    @Mock
    private TemaRepository temas;
    @Mock
    private ComentarioRepository comentarios;
    @Mock
    private CategoriaRepository categorias;
    @Mock
    private RestriccionService restricciones;
    @InjectMocks
    private TemaService servicio;

    @Test
    @SuppressWarnings("unchecked")
    void buscaYListaResumenes() {
        when(temas.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of(Datos.tema(1L, 10L)));

        assertThat(servicio.buscar("estrategia", "mazo", null, null, true, Datos.MODERADOR)).hasSize(1);
        assertThat(servicio.buscar(null, null, null, null, true, null)).hasSize(1);
    }

    @Test
    void elDetalleDeUnVisitanteSoloTraeComentariosVisibles() {
        Tema tema = Datos.tema(1L, 10L);
        when(temas.findById(1L)).thenReturn(Optional.of(tema));
        when(comentarios.findByTemaAndVisibilidadOrderByIdAsc(tema, Visibilidad.VISIBLE)).thenReturn(List.of());

        assertThat(servicio.obtener(1L, null).comentarios()).isEmpty();
        verify(comentarios, never()).findByTemaOrderByIdAsc(tema);
    }

    @Test
    void elModeradorVeTemasOcultosYTodosLosComentarios() {
        Tema tema = Datos.tema(1L, 10L);
        tema.setVisibilidad(Visibilidad.OCULTO);
        when(temas.findById(1L)).thenReturn(Optional.of(tema));
        when(comentarios.findByTemaOrderByIdAsc(tema)).thenReturn(List.of(Datos.comentario(3L, tema, 11L)));

        assertThat(servicio.obtener(1L, Datos.MODERADOR).comentarios()).hasSize(1);
        assertThatThrownBy(() -> servicio.obtener(1L, Datos.AUTOR)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void obtenerFallaSiNoExiste() {
        when(temas.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.obtener(9L, null)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void creaUnTemaEnUnaCategoriaActiva() {
        when(categorias.findById(1L)).thenReturn(Optional.of(Datos.categoria(1L, "imperio")));
        when(temas.save(any(Tema.class))).thenAnswer(inv -> inv.getArgument(0));

        var creado = servicio.crear(DATOS, Datos.AUTOR);

        assertThat(creado.titulo()).isEqualTo("Mazo de Imperio");
        assertThat(creado.autorNombre()).isEqualTo("ana.perez");
        assertThat(creado.productoId()).isEqualTo(15L);
        verify(restricciones).exigirPuedePublicar(10L);
    }

    @Test
    void noCreaEnCategoriasInactivas() {
        Categoria inactiva = Datos.categoria(1L, "cerrada");
        inactiva.setActiva(false);
        when(categorias.findById(1L)).thenReturn(Optional.of(inactiva));

        assertThatThrownBy(() -> servicio.crear(DATOS, Datos.AUTOR)).hasMessageContaining("no está activa");
    }

    @Test
    void unUsuarioRestringidoNoPublica() {
        doThrow(new ReglaNegocioException("Tu cuenta no puede publicar", HttpStatus.FORBIDDEN))
            .when(restricciones).exigirPuedePublicar(10L);

        assertThatThrownBy(() -> servicio.crear(DATOS, Datos.AUTOR)).hasMessageContaining("no puede publicar");
        verify(temas, never()).save(any());
    }

    @Test
    void elAutorEditaSuTema() {
        Tema tema = Datos.tema(1L, 10L);
        when(temas.findById(1L)).thenReturn(Optional.of(tema));
        when(categorias.findById(1L)).thenReturn(Optional.of(Datos.categoria(1L, "imperio")));
        when(comentarios.findByTemaAndVisibilidadOrderByIdAsc(tema, Visibilidad.VISIBLE)).thenReturn(List.of());

        assertThat(servicio.editar(1L, DATOS, Datos.AUTOR).titulo()).isEqualTo("Mazo de Imperio");
    }

    @Test
    void soloElAutorEditaYNoSiEstaCerrado() {
        Tema tema = Datos.tema(1L, 10L);
        when(temas.findById(1L)).thenReturn(Optional.of(tema));

        assertThatThrownBy(() -> servicio.editar(1L, DATOS, Datos.OTRO)).hasMessageContaining("Solo el autor");
        tema.setCerrado(true);
        assertThatThrownBy(() -> servicio.editar(1L, DATOS, Datos.AUTOR)).hasMessageContaining("cerrado u oculto");
        tema.setCerrado(false);
        tema.setVisibilidad(Visibilidad.OCULTO);
        assertThatThrownBy(() -> servicio.editar(1L, DATOS, Datos.AUTOR)).hasMessageContaining("cerrado u oculto");
    }

    @Test
    void elAutorOElAdminEliminan() {
        Tema tema = Datos.tema(1L, 10L);
        when(temas.findById(1L)).thenReturn(Optional.of(tema));

        servicio.eliminar(1L, Datos.ADMIN);
        verify(comentarios).deleteByTema(tema);
        verify(temas).delete(tema);
        assertThatThrownBy(() -> servicio.eliminar(1L, Datos.MODERADOR)).hasMessageContaining("autor o un administrador");
    }

    @Test
    void laModeracionCambiaVisibilidadFijaYCierra() {
        Tema tema = Datos.tema(1L, 10L);
        when(temas.findById(1L)).thenReturn(Optional.of(tema));

        assertThat(servicio.cambiarVisibilidad(1L, Visibilidad.OCULTO).visibilidad()).isEqualTo(Visibilidad.OCULTO);
        assertThat(servicio.fijar(1L, true).fijado()).isTrue();
        assertThat(servicio.cerrar(1L, true).cerrado()).isTrue();
    }
}
