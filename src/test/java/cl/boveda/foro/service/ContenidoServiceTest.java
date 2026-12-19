package cl.boveda.foro.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.boveda.foro.comun.RecursoNoEncontradoException;
import cl.boveda.foro.entity.Tema;
import cl.boveda.foro.entity.TipoContenido;
import cl.boveda.foro.entity.Visibilidad;
import cl.boveda.foro.repository.ComentarioRepository;
import cl.boveda.foro.soporte.Datos;

@ExtendWith(MockitoExtension.class)
class ContenidoServiceTest {

    @Mock
    private TemaService temas;
    @Mock
    private ComentarioService comentariosServicio;
    @Mock
    private ComentarioRepository comentarios;
    @InjectMocks
    private ContenidoService servicio;

    @Test
    void describeTemasYComentarios() {
        Tema tema = Datos.tema(1L, 10L);
        when(temas.buscar(1L)).thenReturn(tema);
        when(comentarios.findById(5L)).thenReturn(Optional.of(Datos.comentario(5L, tema, 11L)));

        var deTema = servicio.obtener(TipoContenido.TEMA, 1L);
        var deComentario = servicio.obtener(TipoContenido.COMENTARIO, 5L);

        assertThat(deTema.autorId()).isEqualTo(10L);
        assertThat(deComentario.temaId()).isEqualTo(1L);
        assertThat(deComentario.autorId()).isEqualTo(11L);
        assertThat(deComentario.titulo()).isEqualTo(tema.getTitulo());
    }

    @Test
    void cambiaVisibilidadSegunElTipo() {
        Tema tema = Datos.tema(1L, 10L);
        when(temas.buscar(1L)).thenReturn(tema);
        when(comentarios.findById(5L)).thenReturn(Optional.of(Datos.comentario(5L, tema, 11L)));

        servicio.cambiarVisibilidad(TipoContenido.TEMA, 1L, Visibilidad.OCULTO);
        servicio.cambiarVisibilidad(TipoContenido.COMENTARIO, 5L, Visibilidad.OCULTO);

        verify(temas).cambiarVisibilidad(1L, Visibilidad.OCULTO);
        verify(comentariosServicio).cambiarVisibilidad(5L, Visibilidad.OCULTO);
    }

    @Test
    void comentarioInexistente() {
        when(comentarios.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.obtener(TipoContenido.COMENTARIO, 9L)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
