package cl.boveda.foro.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cl.boveda.foro.comun.RespuestaApi;
import cl.boveda.foro.dto.CategoriaRequest;
import cl.boveda.foro.dto.CategoriaResponse;
import cl.boveda.foro.seguridad.UsuarioToken;
import cl.boveda.foro.service.CategoriaService;

@RestController
@RequestMapping("/api/foro/categorias")
public class CategoriaController {

    private final CategoriaService servicio;

    public CategoriaController(CategoriaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public RespuestaApi<List<CategoriaResponse>> listar(@RequestParam(defaultValue = "false") boolean incluirInactivas,
                                                        Authentication autenticacion) {
        UsuarioToken lector = Lector.de(autenticacion);
        boolean esAdmin = lector != null && lector.tieneRol("ADMIN");
        return RespuestaApi.ok(servicio.listar(incluirInactivas && esAdmin));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaApi<CategoriaResponse> crear(@Valid @RequestBody CategoriaRequest datos) {
        return RespuestaApi.ok("Categoría creada", servicio.crear(datos));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RespuestaApi<CategoriaResponse> actualizar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest datos) {
        return RespuestaApi.ok("Categoría actualizada", servicio.actualizar(id, datos));
    }
}
