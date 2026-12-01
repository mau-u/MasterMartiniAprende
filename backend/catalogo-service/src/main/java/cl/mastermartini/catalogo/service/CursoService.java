package cl.mastermartini.catalogo.service;

import cl.mastermartini.catalogo.api.CursoDtos;
import cl.mastermartini.catalogo.domain.CursoEntity;
import cl.mastermartini.catalogo.repository.CursoRepository;
import cl.mastermartini.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class CursoService {
    private final CursoRepository cursos;
    public CursoService(CursoRepository cursos) { this.cursos = cursos; }

    @Transactional(readOnly = true)
    public List<CursoDtos.CursoResponse> listar() {
        return cursos.findByActivoTrueOrderByIdAsc().stream().map(CursoDtos.CursoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public CursoDtos.CursoResponse obtener(Integer id) { return CursoDtos.CursoResponse.desde(buscar(id)); }

    @Transactional
    public CursoDtos.CursoResponse crear(CursoDtos.CursoRequest request) {
        CursoEntity curso = new CursoEntity(request.titulo().trim(), request.categoria().trim(),
                request.descripcion().trim(), request.nivel().trim(), request.cantidadClases(),
                limpiar(request.imagenKey()), CurrentUser.email());
        return CursoDtos.CursoResponse.desde(cursos.save(curso));
    }

    @Transactional
    public CursoDtos.CursoResponse actualizar(Integer id, CursoDtos.CursoRequest request) {
        CursoEntity curso = buscar(id);
        comprobarPropiedad(curso);
        curso.actualizar(request.titulo().trim(), request.categoria().trim(), request.descripcion().trim(),
                request.nivel().trim(), request.cantidadClases(), limpiar(request.imagenKey()));
        return CursoDtos.CursoResponse.desde(cursos.save(curso));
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
}
