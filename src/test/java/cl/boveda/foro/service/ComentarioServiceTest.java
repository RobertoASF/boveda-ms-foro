package cl.boveda.foro.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.boveda.foro.comun.RecursoNoEncontradoException;
import cl.boveda.foro.dto.ComentarioRequest;
import cl.boveda.foro.entity.Comentario;
import cl.boveda.foro.entity.Tema;
import cl.boveda.foro.entity.Visibilidad;
import cl.boveda.foro.repository.ComentarioRepository;
import cl.boveda.foro.soporte.Datos;

@ExtendWith(MockitoExtension.class)
class ComentarioServiceTest {

    private static final ComentarioRequest DATOS = new ComentarioRequest("  Usa el sobre de Ragnarok  ");

    @Mock
    private ComentarioRepository comentarios;
    @Mock
    private TemaService temas;
    @Mock
    private RestriccionService restricciones;
    @InjectMocks
    private ComentarioService servicio;

    @Test
    void comentaYActualizaElContador() {
        Tema tema = Datos.tema(1L, 10L);
        when(temas.buscarVisible(1L, Datos.OTRO)).thenReturn(tema);
        when(comentarios.save(any(Comentario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(comentarios.countByTemaAndVisibilidad(tema, Visibilidad.VISIBLE)).thenReturn(3L);

        var creado = servicio.comentar(1L, DATOS, Datos.OTRO);

        assertThat(creado.contenido()).isEqualTo("Usa el sobre de Ragnarok");
        assertThat(tema.getCantidadComentarios()).isEqualTo(3);
        verify(restricciones).exigirPuedePublicar(11L);
    }

    @Test
    void noComentaEnTemasCerradosNiOcultos() {
        Tema tema = Datos.tema(1L, 10L);
        tema.setCerrado(true);
        when(temas.buscarVisible(1L, Datos.OTRO)).thenReturn(tema);
        assertThatThrownBy(() -> servicio.comentar(1L, DATOS, Datos.OTRO)).hasMessageContaining("no admite");

        Tema oculto = Datos.tema(2L, 10L);
        oculto.setVisibilidad(Visibilidad.OCULTO);
        when(temas.buscarVisible(2L, Datos.MODERADOR)).thenReturn(oculto);
        assertThatThrownBy(() -> servicio.comentar(2L, DATOS, Datos.MODERADOR)).hasMessageContaining("no admite");
    }

    @Test
    void obtenerRespetaLaVisibilidad() {
        Comentario comentario = Datos.comentario(5L, Datos.tema(1L, 10L), 11L);
        comentario.setVisibilidad(Visibilidad.OCULTO);
        when(comentarios.findById(5L)).thenReturn(Optional.of(comentario));

        assertThat(servicio.obtener(5L, Datos.MODERADOR).id()).isEqualTo(5L);
        assertThatThrownBy(() -> servicio.obtener(5L, null)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void elAutorEditaSuComentarioVisible() {
        Comentario comentario = Datos.comentario(5L, Datos.tema(1L, 10L), 11L);
        when(comentarios.findById(5L)).thenReturn(Optional.of(comentario));

        var editado = servicio.editar(5L, DATOS, Datos.OTRO);
        assertThat(editado.fechaEdicion()).isNotNull();

        assertThatThrownBy(() -> servicio.editar(5L, DATOS, Datos.AUTOR)).hasMessageContaining("Solo el autor");
        comentario.setVisibilidad(Visibilidad.OCULTO);
        assertThatThrownBy(() -> servicio.editar(5L, DATOS, Datos.OTRO)).hasMessageContaining("ocultado");
    }

    @Test
    void eliminaYRecuenta() {
        Tema tema = Datos.tema(1L, 10L);
        tema.setCantidadComentarios(1);
        Comentario comentario = Datos.comentario(5L, tema, 11L);
        when(comentarios.findById(5L)).thenReturn(Optional.of(comentario));
        when(comentarios.countByTemaAndVisibilidad(tema, Visibilidad.VISIBLE)).thenReturn(0L);

        servicio.eliminar(5L, Datos.OTRO);

        verify(comentarios).delete(comentario);
        assertThat(tema.getCantidadComentarios()).isZero();
    }

    @Test
    void ocultarDescuentaDelContador() {
        Tema tema = Datos.tema(1L, 10L);
        Comentario comentario = Datos.comentario(5L, tema, 11L);
        when(comentarios.findById(5L)).thenReturn(Optional.of(comentario));
        when(comentarios.countByTemaAndVisibilidad(tema, Visibilidad.VISIBLE)).thenReturn(2L);

        assertThat(servicio.cambiarVisibilidad(5L, Visibilidad.OCULTO).visibilidad()).isEqualTo(Visibilidad.OCULTO);
        assertThat(tema.getCantidadComentarios()).isEqualTo(2);
    }

    @Test
    void fallaSiNoExiste() {
        when(comentarios.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.eliminar(9L, Datos.ADMIN)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
