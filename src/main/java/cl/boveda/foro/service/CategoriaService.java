package cl.boveda.foro.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.boveda.foro.comun.RecursoNoEncontradoException;
import cl.boveda.foro.comun.ReglaNegocioException;
import cl.boveda.foro.dto.CategoriaRequest;
import cl.boveda.foro.dto.CategoriaResponse;
import cl.boveda.foro.entity.Categoria;
import cl.boveda.foro.mapper.ForoMapper;
import cl.boveda.foro.repository.CategoriaRepository;
import cl.boveda.foro.repository.TemaRepository;
import cl.boveda.foro.repository.TemaRepository.ConteoCategoria;

@Service
public class CategoriaService {

    private final CategoriaRepository categorias;
    private final TemaRepository temas;

    public CategoriaService(CategoriaRepository categorias, TemaRepository temas) {
        this.categorias = categorias;
        this.temas = temas;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar(boolean incluirInactivas) {
        Map<Long, Long> conteo = temas.contarVisiblesPorCategoria().stream()
            .collect(Collectors.toMap(ConteoCategoria::getCategoriaId, ConteoCategoria::getCantidad));
        List<Categoria> encontradas = incluirInactivas
            ? categorias.findAllByOrderByOrdenAsc()
            : categorias.findByActivaTrueOrderByOrdenAsc();
        return encontradas.stream()
            .map(categoria -> ForoMapper.aRespuesta(categoria, conteo.getOrDefault(categoria.getId(), 0L)))
            .toList();
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest datos) {
        if (categorias.existsBySlug(datos.slug())) {
            throw new ReglaNegocioException("Ya existe una categoría con ese identificador", HttpStatus.CONFLICT);
        }
        Categoria categoria = new Categoria();
        copiar(datos, categoria);
        return ForoMapper.aRespuesta(categorias.save(categoria), 0);
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest datos) {
        Categoria categoria = categorias.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Categoría", id));
        if (categorias.existsBySlugAndIdNot(datos.slug(), id)) {
            throw new ReglaNegocioException("Ya existe una categoría con ese identificador", HttpStatus.CONFLICT);
        }
        copiar(datos, categoria);
        return ForoMapper.aRespuesta(categoria, 0);
    }

    private static void copiar(CategoriaRequest datos, Categoria destino) {
        destino.setNombre(datos.nombre().trim());
        destino.setSlug(datos.slug());
        destino.setDescripcion(datos.descripcion().trim());
        destino.setEdicionCodigo(datos.edicionCodigo() == null || datos.edicionCodigo().isBlank() ? null : datos.edicionCodigo());
        destino.setOrden(datos.orden());
        destino.setActiva(!Boolean.FALSE.equals(datos.activa()));
    }
}
