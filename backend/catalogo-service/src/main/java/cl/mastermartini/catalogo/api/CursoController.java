package cl.mastermartini.catalogo.api;

import cl.mastermartini.catalogo.service.CursoService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CursoController {
    private final CursoService service;
    public CursoController(CursoService service) { this.service = service; }
    @GetMapping public List<CursoDtos.CursoResponse> listar() { return service.listar(); }
    @GetMapping("/{id}") public CursoDtos.CursoResponse obtener(@PathVariable Integer id) { return service.obtener(id); }
    @PostMapping @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMINISTRADOR')")
    public CursoDtos.CursoResponse crear(@Valid @RequestBody CursoDtos.CursoRequest request) { return service.crear(request); }
    @PutMapping("/{id}") @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMINISTRADOR')")
    public CursoDtos.CursoResponse actualizar(@PathVariable Integer id, @Valid @RequestBody CursoDtos.CursoRequest request) {
        return service.actualizar(id, request);
    }
    @DeleteMapping("/{id}") @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMINISTRADOR')")
    public void eliminar(@PathVariable Integer id) { service.eliminar(id); }
}
