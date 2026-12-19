package cl.boveda.foro.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import cl.boveda.foro.soporte.Datos;

class ForoMapperTest {

    @Test
    void elExtractoCompactaEspaciosYRecortaTextosLargos() {
        assertThat(ForoMapper.extracto("  hola \n\n mundo  ")).isEqualTo("hola mundo");
        String largo = "a".repeat(400);
        assertThat(ForoMapper.extracto(largo)).hasSize(ForoMapper.LARGO_EXTRACTO).endsWith("…");
    }

    @Test
    void mapeaTemaConSusComentarios() {
        var tema = Datos.tema(5L, 10L);
        var detalle = ForoMapper.detalle(tema, List.of(Datos.comentario(7L, tema, 11L)));

        assertThat(detalle.categoria().slug()).isEqualTo("estrategia");
        assertThat(detalle.comentarios()).singleElement().satisfies(c -> assertThat(c.temaId()).isEqualTo(5L));
        assertThat(ForoMapper.aRespuesta(tema.getCategoria(), 3).cantidadTemas()).isEqualTo(3);
    }
}
