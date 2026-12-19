package cl.boveda.foro.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.boveda.foro.comun.RecursoNoEncontradoException;
import cl.boveda.foro.comun.ReglaNegocioException;
import cl.boveda.foro.dto.CategoriaRequest;
import cl.boveda.foro.entity.Categoria;
import cl.boveda.foro.repository.CategoriaRepository;
import cl.boveda.foro.repository.TemaRepository;
import cl.boveda.foro.repository.TemaRepository.ConteoCategoria;
import cl.boveda.foro.soporte.Datos;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categorias;
    @Mock
    private TemaRepository temas;
    @InjectMocks
    private CategoriaService servicio;

    private static final CategoriaRequest DATOS =
        new CategoriaRequest(" Primera Era ", "primera-era", " Debates de la edición ", "PRIMERA_ERA", 2, null);

    @Test
    void listaCategoriasConLaCantidadDeTemasVisibles() {
        ConteoCategoria conteo = new ConteoCategoria() {
            public Long getCategoriaId() {
                return 1L;
            }

            public Long getCantidad() {
                return 4L;
            }
        };
        when(temas.contarVisiblesPorCategoria()).thenReturn(List.of(conteo));
        when(categorias.findByActivaTrueOrderByOrdenAsc()).thenReturn(List.of(Datos.categoria(1L, "a"), Datos.categoria(2L, "b")));
        when(categorias.findAllByOrderByOrdenAsc()).thenReturn(List.of());

        assertThat(servicio.listar(false)).extracting("cantidadTemas").containsExactly(4L, 0L);
        assertThat(servicio.listar(true)).isEmpty();
    }

    @Test
    void creaUnaCategoriaLimpiandoLosTextos() {
        when(categorias.existsBySlug("primera-era")).thenReturn(false);
        when(categorias.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));

        var creada = servicio.crear(DATOS);

        assertThat(creada.nombre()).isEqualTo("Primera Era");
        assertThat(creada.edicionCodigo()).isEqualTo("PRIMERA_ERA");
        assertThat(creada.activa()).isTrue();
    }

    @Test
    void noRepiteElIdentificador() {
        when(categorias.existsBySlug("primera-era")).thenReturn(true);
        assertThatThrownBy(() -> servicio.crear(DATOS)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void actualizaYPuedeDesactivar() {
        Categoria existente = Datos.categoria(1L, "vieja");
        when(categorias.findById(1L)).thenReturn(Optional.of(existente));
        when(categorias.existsBySlugAndIdNot("primera-era", 1L)).thenReturn(false);

        var actualizada = servicio.actualizar(1L, new CategoriaRequest("Primera Era", "primera-era", "Texto", "", 1, false));

        assertThat(actualizada.slug()).isEqualTo("primera-era");
        assertThat(actualizada.edicionCodigo()).isNull();
        assertThat(actualizada.activa()).isFalse();
    }

    @Test
    void actualizarValidaExistenciaEIdentificador() {
        when(categorias.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.actualizar(9L, DATOS)).isInstanceOf(RecursoNoEncontradoException.class);

        when(categorias.findById(1L)).thenReturn(Optional.of(Datos.categoria(1L, "x")));
        when(categorias.existsBySlugAndIdNot("primera-era", 1L)).thenReturn(true);
        assertThatThrownBy(() -> servicio.actualizar(1L, DATOS)).isInstanceOf(ReglaNegocioException.class);
    }
}
