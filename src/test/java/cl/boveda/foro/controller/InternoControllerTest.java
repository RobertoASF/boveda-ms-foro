package cl.boveda.foro.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import cl.boveda.foro.config.SeguridadConfig;
import cl.boveda.foro.dto.ContenidoResponse;
import cl.boveda.foro.dto.RestriccionRequest;
import cl.boveda.foro.dto.RestriccionResponse;
import cl.boveda.foro.entity.TipoContenido;
import cl.boveda.foro.entity.Visibilidad;
import cl.boveda.foro.service.ContenidoService;
import cl.boveda.foro.service.RestriccionService;

@WebMvcTest(InternoController.class)
@Import(SeguridadConfig.class)
@ActiveProfiles("test")
class InternoControllerTest {

    private static final String CLAVE = "clave-interna-pruebas";
    private static final ContenidoResponse CONTENIDO = new ContenidoResponse(TipoContenido.COMENTARIO, 5L, 1L,
        "Mazo", "texto", 11L, "otro", Visibilidad.VISIBLE);

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ContenidoService contenido;
    @MockitoBean
    private RestriccionService restricciones;

    @Test
    void consultaYOcultaContenidoConLaClave() throws Exception {
        when(contenido.obtener(TipoContenido.COMENTARIO, 5L)).thenReturn(CONTENIDO);
        when(contenido.cambiarVisibilidad(TipoContenido.COMENTARIO, 5L, Visibilidad.OCULTO)).thenReturn(CONTENIDO);

        mvc.perform(get("/interno/foro/contenido/COMENTARIO/5").header(InternoController.CABECERA, CLAVE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.datos.autorId").value(11));
        mvc.perform(patch("/interno/foro/contenido/COMENTARIO/5/visibilidad").header(InternoController.CABECERA, CLAVE)
                .contentType(MediaType.APPLICATION_JSON).content("{\"visibilidad\":\"OCULTO\"}"))
            .andExpect(status().isOk());
    }

    @Test
    void aplicaYLevantaRestricciones() throws Exception {
        when(restricciones.aplicar(eq(10L), any(RestriccionRequest.class)))
            .thenReturn(new RestriccionResponse(10L, null, "Estafa", null, 3));

        mvc.perform(put("/interno/foro/restricciones/10").header(InternoController.CABECERA, CLAVE)
                .contentType(MediaType.APPLICATION_JSON).content("{\"motivo\":\"Estafa\",\"ocultarContenido\":true}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.datos.contenidoOcultado").value(3));
        mvc.perform(delete("/interno/foro/restricciones/10").header(InternoController.CABECERA, CLAVE))
            .andExpect(status().isOk());
        verify(restricciones).levantar(10L);
    }

    @Test
    void sinClaveOConClaveErroneaResponde403() throws Exception {
        mvc.perform(get("/interno/foro/contenido/TEMA/1")).andExpect(status().isForbidden());
        mvc.perform(delete("/interno/foro/restricciones/10").header(InternoController.CABECERA, "otra"))
            .andExpect(status().isForbidden());
        verifyNoInteractions(contenido, restricciones);
    }

    @Test
    void validaElTipoYElCuerpo() throws Exception {
        mvc.perform(get("/interno/foro/contenido/PRODUCTO/1").header(InternoController.CABECERA, CLAVE))
            .andExpect(status().isBadRequest());
        mvc.perform(put("/interno/foro/restricciones/10").header(InternoController.CABECERA, CLAVE)
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.datos.motivo").exists());
    }
}
