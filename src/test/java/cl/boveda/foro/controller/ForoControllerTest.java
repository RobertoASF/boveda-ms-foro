package cl.boveda.foro.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import cl.boveda.foro.config.SeguridadConfig;
import cl.boveda.foro.dto.CategoriaRequest;
import cl.boveda.foro.dto.ComentarioRequest;
import cl.boveda.foro.dto.TemaRequest;
import cl.boveda.foro.entity.Visibilidad;
import cl.boveda.foro.mapper.ForoMapper;
import cl.boveda.foro.seguridad.UsuarioToken;
import cl.boveda.foro.service.CategoriaService;
import cl.boveda.foro.service.ComentarioService;
import cl.boveda.foro.service.TemaService;
import cl.boveda.foro.soporte.Datos;
import cl.boveda.foro.soporte.Tokens;

@WebMvcTest({CategoriaController.class, TemaController.class, ComentarioController.class})
@Import(SeguridadConfig.class)
@ActiveProfiles("test")
class ForoControllerTest {

    private static final String TEMA = "{\"categoriaId\":1,\"titulo\":\"Mazo de Imperio\",\"contenido\":\"¿Qué cartas usar contra aliados?\"}";
    private static final String CATEGORIA = "{\"nombre\":\"Imperio\",\"slug\":\"imperio\",\"descripcion\":\"Debates\",\"orden\":3}";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CategoriaService categorias;
    @MockitoBean
    private TemaService temas;
    @MockitoBean
    private ComentarioService comentarios;

    private static UsuarioToken usuario(long id, String rol) {
        return new UsuarioToken(id, "usuario" + id, rol);
    }

    @Test
    void cualquieraLeeCategoriasTemasYComentarios() throws Exception {
        var tema = Datos.tema(1L, 10L);
        when(categorias.listar(false)).thenReturn(List.of(ForoMapper.aRespuesta(tema.getCategoria(), 2)));
        when(temas.buscar(eq("estrategia"), isNull(), isNull(), isNull(), eq(false), isNull()))
            .thenReturn(List.of(ForoMapper.resumen(tema)));
        when(temas.obtener(1L, null)).thenReturn(ForoMapper.detalle(tema, List.of()));
        when(comentarios.obtener(5L, null)).thenReturn(ForoMapper.aRespuesta(Datos.comentario(5L, tema, 11L)));

        mvc.perform(get("/api/foro/categorias")).andExpect(status().isOk())
            .andExpect(jsonPath("$.datos[0].cantidadTemas").value(2));
        mvc.perform(get("/api/foro/temas").param("categoria", "estrategia")).andExpect(status().isOk())
            .andExpect(jsonPath("$.datos[0].extracto").exists());
        mvc.perform(get("/api/foro/temas/1")).andExpect(status().isOk());
        mvc.perform(get("/api/foro/comentarios/5")).andExpect(status().isOk());
    }

    @Test
    void conSesionElModeradorPideOcultosYElAdminLasInactivas() throws Exception {
        mvc.perform(get("/api/foro/temas").param("incluirOcultos", "true").with(Tokens.como(2, "MODERADOR")))
            .andExpect(status().isOk());
        verify(temas).buscar(null, null, null, null, true, usuario(2, "MODERADOR"));

        mvc.perform(get("/api/foro/categorias").param("incluirInactivas", "true").with(Tokens.como(1, "ADMIN")))
            .andExpect(status().isOk());
        verify(categorias).listar(true);
        mvc.perform(get("/api/foro/categorias").param("incluirInactivas", "true").with(Tokens.como(10, "CLIENTE")))
            .andExpect(status().isOk());
        verify(categorias, org.mockito.Mockito.times(1)).listar(false);
    }

    @Test
    void publicarRequiereSesion() throws Exception {
        mvc.perform(post("/api/foro/temas").contentType(MediaType.APPLICATION_JSON).content(TEMA))
            .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/foro/temas/1/comentarios").contentType(MediaType.APPLICATION_JSON).content("{\"contenido\":\"Hola\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void elUsuarioPublicaEditaYEliminaTemas() throws Exception {
        var detalle = ForoMapper.detalle(Datos.tema(1L, 10L), List.of());
        when(temas.crear(any(TemaRequest.class), eq(usuario(10, "CLIENTE")))).thenReturn(detalle);
        when(temas.editar(eq(1L), any(TemaRequest.class), eq(usuario(10, "CLIENTE")))).thenReturn(detalle);

        mvc.perform(post("/api/foro/temas").with(Tokens.como(10, "CLIENTE")).contentType(MediaType.APPLICATION_JSON).content(TEMA))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.mensaje").value("Tema publicado"));
        mvc.perform(put("/api/foro/temas/1").with(Tokens.como(10, "CLIENTE")).contentType(MediaType.APPLICATION_JSON).content(TEMA))
            .andExpect(status().isOk());
        mvc.perform(delete("/api/foro/temas/1").with(Tokens.como(10, "CLIENTE"))).andExpect(status().isOk());
        verify(temas).eliminar(1L, usuario(10, "CLIENTE"));
    }

    @Test
    void validaElTema() throws Exception {
        mvc.perform(post("/api/foro/temas").with(Tokens.como(10, "CLIENTE")).contentType(MediaType.APPLICATION_JSON)
                .content("{\"titulo\":\"Hola\",\"contenido\":\"corto\",\"productoId\":-1}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.datos.categoriaId").exists())
            .andExpect(jsonPath("$.datos.titulo").exists())
            .andExpect(jsonPath("$.datos.contenido").exists())
            .andExpect(jsonPath("$.datos.productoId").exists());
    }

    @Test
    void elUsuarioComentaEditaYElimina() throws Exception {
        var respuesta = ForoMapper.aRespuesta(Datos.comentario(5L, Datos.tema(1L, 10L), 11L));
        when(comentarios.comentar(eq(1L), any(ComentarioRequest.class), eq(usuario(11, "CLIENTE")))).thenReturn(respuesta);
        when(comentarios.editar(eq(5L), any(ComentarioRequest.class), eq(usuario(11, "CLIENTE")))).thenReturn(respuesta);
        String cuerpo = "{\"contenido\":\"Prueba con más aliados\"}";

        mvc.perform(post("/api/foro/temas/1/comentarios").with(Tokens.como(11, "CLIENTE"))
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
            .andExpect(status().isCreated());
        mvc.perform(put("/api/foro/comentarios/5").with(Tokens.como(11, "CLIENTE"))
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
            .andExpect(status().isOk());
        mvc.perform(delete("/api/foro/comentarios/5").with(Tokens.como(11, "CLIENTE"))).andExpect(status().isOk());
        mvc.perform(post("/api/foro/temas/1/comentarios").with(Tokens.como(11, "CLIENTE"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"contenido\":\"\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void laModeracionOcultaFijaYCierra() throws Exception {
        var resumen = ForoMapper.resumen(Datos.tema(1L, 10L));
        when(temas.cambiarVisibilidad(1L, Visibilidad.OCULTO)).thenReturn(resumen);
        when(temas.fijar(1L, true)).thenReturn(resumen);
        when(temas.fijar(1L, false)).thenReturn(resumen);
        when(temas.cerrar(eq(1L), anyBoolean())).thenReturn(resumen);
        when(comentarios.cambiarVisibilidad(5L, Visibilidad.OCULTO))
            .thenReturn(ForoMapper.aRespuesta(Datos.comentario(5L, Datos.tema(1L, 10L), 11L)));

        mvc.perform(patch("/api/foro/temas/1/visibilidad").with(Tokens.como(2, "MODERADOR"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"visibilidad\":\"OCULTO\"}"))
            .andExpect(status().isOk());
        mvc.perform(patch("/api/foro/temas/1/fijar").with(Tokens.como(2, "MODERADOR"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"valor\":true}"))
            .andExpect(jsonPath("$.mensaje").value("Tema fijado"));
        mvc.perform(patch("/api/foro/temas/1/fijar").with(Tokens.como(1, "ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"valor\":false}"))
            .andExpect(jsonPath("$.mensaje").value("Tema desfijado"));
        mvc.perform(patch("/api/foro/temas/1/cerrar").with(Tokens.como(2, "MODERADOR"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"valor\":true}"))
            .andExpect(jsonPath("$.mensaje").value("Tema cerrado"));
        mvc.perform(patch("/api/foro/temas/1/cerrar").with(Tokens.como(2, "MODERADOR"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"valor\":false}"))
            .andExpect(jsonPath("$.mensaje").value("Tema reabierto"));
        mvc.perform(patch("/api/foro/comentarios/5/visibilidad").with(Tokens.como(2, "MODERADOR"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"visibilidad\":\"OCULTO\"}"))
            .andExpect(status().isOk());
    }

    @Test
    void unClienteNoModeraNiAdministraCategorias() throws Exception {
        mvc.perform(patch("/api/foro/temas/1/visibilidad").with(Tokens.como(10, "CLIENTE"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"visibilidad\":\"OCULTO\"}"))
            .andExpect(status().isForbidden());
        mvc.perform(post("/api/foro/categorias").with(Tokens.como(2, "MODERADOR"))
                .contentType(MediaType.APPLICATION_JSON).content(CATEGORIA))
            .andExpect(status().isForbidden());
    }

    @Test
    void elAdminGestionaCategorias() throws Exception {
        var respuesta = ForoMapper.aRespuesta(Datos.categoria(3L, "imperio"), 0);
        when(categorias.crear(any(CategoriaRequest.class))).thenReturn(respuesta);
        when(categorias.actualizar(eq(3L), any(CategoriaRequest.class))).thenReturn(respuesta);

        mvc.perform(post("/api/foro/categorias").with(Tokens.como(1, "ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(CATEGORIA))
            .andExpect(status().isCreated());
        mvc.perform(put("/api/foro/categorias/3").with(Tokens.como(1, "ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(CATEGORIA))
            .andExpect(status().isOk());
        mvc.perform(post("/api/foro/categorias").with(Tokens.como(1, "ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"x\",\"slug\":\"Con Espacios\",\"edicionCodigo\":\"OTRA\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.datos.slug").exists())
            .andExpect(jsonPath("$.datos.edicionCodigo").exists())
            .andExpect(jsonPath("$.datos.orden").exists());
    }
}
