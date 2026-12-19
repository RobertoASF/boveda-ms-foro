package cl.boveda.foro.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.boveda.foro.dto.RestriccionRequest;
import cl.boveda.foro.entity.Comentario;
import cl.boveda.foro.entity.Restriccion;
import cl.boveda.foro.entity.Tema;
import cl.boveda.foro.entity.Visibilidad;
import cl.boveda.foro.repository.ComentarioRepository;
import cl.boveda.foro.repository.RestriccionRepository;
import cl.boveda.foro.repository.TemaRepository;
import cl.boveda.foro.soporte.Datos;

@ExtendWith(MockitoExtension.class)
class RestriccionServiceTest {

    @Mock
    private RestriccionRepository restricciones;
    @Mock
    private TemaRepository temas;
    @Mock
    private ComentarioRepository comentarios;
    @InjectMocks
    private RestriccionService servicio;

    private static Restriccion restriccion(LocalDateTime hasta) {
        Restriccion restriccion = new Restriccion();
        restriccion.setUsuarioId(10L);
        restriccion.setHasta(hasta);
        restriccion.setMotivo("Spam");
        return restriccion;
    }

    @Test
    void sinRestriccionOVencidaPuedePublicar() {
        when(restricciones.findById(10L)).thenReturn(Optional.empty());
        assertThatCode(() -> servicio.exigirPuedePublicar(10L)).doesNotThrowAnyException();

        when(restricciones.findById(10L)).thenReturn(Optional.of(restriccion(LocalDateTime.now().minusDays(1))));
        assertThatCode(() -> servicio.exigirPuedePublicar(10L)).doesNotThrowAnyException();
    }

    @Test
    void unaSuspensionVigenteIndicaLaFecha() {
        when(restricciones.findById(10L)).thenReturn(Optional.of(restriccion(LocalDateTime.of(2099, 1, 31, 18, 0))));
        assertThatThrownBy(() -> servicio.exigirPuedePublicar(10L)).hasMessage(
            "Tu cuenta no puede publicar hasta el 31-01-2099 18:00. Motivo: Spam");
    }

    @Test
    void unBaneoEsPermanente() {
        when(restricciones.findById(10L)).thenReturn(Optional.of(restriccion(null)));
        assertThatThrownBy(() -> servicio.exigirPuedePublicar(10L)).hasMessageContaining("de forma permanente");
    }

    @Test
    void aplicaUnaSuspensionSinOcultarContenido() {
        when(restricciones.findById(10L)).thenReturn(Optional.empty());
        LocalDateTime hasta = LocalDateTime.now().plusDays(7);

        var aplicada = servicio.aplicar(10L, new RestriccionRequest(hasta, " Lenguaje ofensivo ", null));

        assertThat(aplicada.hasta()).isEqualTo(hasta);
        assertThat(aplicada.motivo()).isEqualTo("Lenguaje ofensivo");
        assertThat(aplicada.contenidoOcultado()).isZero();
        verify(restricciones).save(any(Restriccion.class));
        verify(temas, never()).findByAutorId(any());
    }

    @Test
    void unBaneoPuedeOcultarTodoElContenido() {
        Tema suyo = Datos.tema(1L, 10L);
        Tema ajeno = Datos.tema(2L, 11L);
        Comentario comentario = Datos.comentario(5L, ajeno, 10L);
        when(restricciones.findById(10L)).thenReturn(Optional.of(restriccion(LocalDateTime.now().plusDays(1))));
        when(temas.findByAutorId(10L)).thenReturn(List.of(suyo));
        when(comentarios.findByAutorId(10L)).thenReturn(List.of(comentario));
        when(comentarios.countByTemaAndVisibilidad(ajeno, Visibilidad.VISIBLE)).thenReturn(4L);

        var aplicada = servicio.aplicar(10L, new RestriccionRequest(null, "Estafa", true));

        assertThat(aplicada.hasta()).isNull();
        assertThat(aplicada.contenidoOcultado()).isEqualTo(2);
        assertThat(suyo.getVisibilidad()).isEqualTo(Visibilidad.OCULTO);
        assertThat(comentario.getVisibilidad()).isEqualTo(Visibilidad.OCULTO);
        assertThat(ajeno.getCantidadComentarios()).isEqualTo(4);
    }

    @Test
    void rechazaFechasPasadasYLevanta() {
        assertThatThrownBy(() -> servicio.aplicar(10L,
            new RestriccionRequest(LocalDateTime.now().minusHours(1), "x", false))).hasMessageContaining("futura");

        servicio.levantar(10L);
        verify(restricciones).deleteById(10L);
    }
}
