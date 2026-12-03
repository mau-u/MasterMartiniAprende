package cl.mastermartini.catalogo.service;

import cl.mastermartini.catalogo.api.CursoDtos;
import cl.mastermartini.catalogo.domain.CursoEntity;
import cl.mastermartini.catalogo.repository.CursoRepository;
import cl.mastermartini.security.CurrentUser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class CursoService {
    private final CursoRepository cursos;
    private final ObjectMapper mapper;
    public CursoService(CursoRepository cursos, ObjectMapper mapper) {
        this.cursos = cursos;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<CursoDtos.CursoResponse> listar() {
        return cursos.findByActivoTrueOrderByIdAsc().stream()
                .map(curso -> CursoDtos.CursoResponse.desde(curso, mapper)).toList();
    }

    @Transactional(readOnly = true)
    public CursoDtos.CursoResponse obtener(Integer id) {
        return CursoDtos.CursoResponse.desde(buscar(id), mapper);
    }

    @Transactional
    public CursoDtos.CursoResponse crear(CursoDtos.CursoRequest request) {
        var clases = request.clases() == null ? List.<CursoDtos.ClaseCurso>of() : request.clases();
        if (clases.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Agrega al menos una clase con su receta y pasos antes de crear el curso.");
        }
        CursoEntity curso = new CursoEntity(request.titulo().trim(), request.categoria().trim(),
                request.descripcion().trim(), request.nivel().trim(), clases.size(),
                limpiar(request.imagenKey()), CurrentUser.email(), serializar(clases));
        return CursoDtos.CursoResponse.desde(cursos.save(curso), mapper);
    }

    @Transactional
    public CursoDtos.CursoResponse actualizar(Integer id, CursoDtos.CursoRequest request) {
        CursoEntity curso = buscar(id);
        comprobarPropiedad(curso);
        var clases = request.clases() == null ? List.<CursoDtos.ClaseCurso>of() : request.clases();
        String clasesJson = clases.isEmpty() ? curso.getClasesJson() : serializar(clases);
        int cantidadClases = clases.isEmpty() ? curso.getCantidadClases() : clases.size();
        curso.actualizar(request.titulo().trim(), request.categoria().trim(), request.descripcion().trim(),
                request.nivel().trim(), cantidadClases, limpiar(request.imagenKey()), clasesJson);
        return CursoDtos.CursoResponse.desde(cursos.save(curso), mapper);
    }

    @Transactional
    public void eliminar(Integer id) {
        CursoEntity curso = buscar(id);
        comprobarPropiedad(curso);
        curso.desactivar();
        cursos.save(curso);
    }

    private CursoEntity buscar(Integer id) {
        CursoEntity curso = cursos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el curso."));
        if (!curso.isActivo()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el curso.");
        return curso;
    }
    private void comprobarPropiedad(CursoEntity curso) {
        if (!CurrentUser.hasRole("ADMINISTRADOR") && !curso.getInstructorEmail().equals(CurrentUser.email())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puedes editar tus propios cursos.");
        }
    }
    private static String limpiar(String value) { return value == null || value.isBlank() ? null : value.trim(); }

    private String serializar(List<CursoDtos.ClaseCurso> clases) {
        try {
            return mapper.writeValueAsString(clases);
        } catch (JsonProcessingException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No se pudo guardar el contenido de las clases.", error);
        }
    }
}
