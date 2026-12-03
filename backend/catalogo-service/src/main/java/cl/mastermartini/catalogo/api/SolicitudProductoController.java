package cl.mastermartini.catalogo.api;

import cl.mastermartini.catalogo.domain.SolicitudProductoEntity;
import cl.mastermartini.catalogo.repository.SolicitudProductoRepository;
import cl.mastermartini.security.CurrentUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/contact/requests")
public class SolicitudProductoController {
    private final SolicitudProductoRepository repository;

    public SolicitudProductoController(SolicitudProductoRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('APRENDIZ','EMPRENDEDOR','INSTRUCTOR','ADMINISTRADOR')")
    @Transactional
    public SolicitudResponse crear(@Valid @RequestBody SolicitudRequest request) {
        var entity = repository.save(new SolicitudProductoEntity(
                CurrentUser.email(), request.nombre().trim(), request.correo().trim().toLowerCase(),
                limpiar(request.telefono()), limpiar(request.tipoNegocio()),
                request.productosSeleccionados().trim(), limpiar(request.mensaje()),
                request.subtotalReferencia()));
        return SolicitudResponse.from(entity);
    }

    @GetMapping("/admin")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','INSTRUCTOR')")
    public List<SolicitudResponse> listarParaAdministracion() {
        return repository.findTop100ByOrderByCreadaEnDesc().stream().map(SolicitudResponse::from).toList();
    }

    @PatchMapping("/admin/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','INSTRUCTOR')")
    @Transactional
    public SolicitudResponse actualizarEstado(@PathVariable Long id, @RequestBody EstadoRequest request) {
        if (!List.of("PENDIENTE", "CONTACTADA", "CERRADA").contains(request.estado())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado de solicitud no válido.");
        }
        var entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la solicitud."));
        entity.actualizarEstado(request.estado());
        return SolicitudResponse.from(repository.save(entity));
    }

    private static String limpiar(String value) { return value == null || value.isBlank() ? null : value.trim(); }

    public record SolicitudRequest(
            @NotBlank @Size(max = 100) String nombre,
            @NotBlank @Email @Size(max = 160) String correo,
            @Size(max = 30) String telefono,
            @Size(max = 100) String tipoNegocio,
            @NotBlank @Size(max = 4000) String productosSeleccionados,
            @Size(max = 1000) String mensaje,
            @Min(0) Integer subtotalReferencia) { }

    public record EstadoRequest(String estado) { }

    public record SolicitudResponse(Long id, String nombre, String correo, String telefono,
                                    String tipoNegocio, String productosSeleccionados, String mensaje,
                                    Integer subtotalReferencia, String estado, Instant creadaEn) {
        static SolicitudResponse from(SolicitudProductoEntity entity) {
            return new SolicitudResponse(entity.getId(), entity.getNombre(), entity.getCorreoContacto(),
                    entity.getTelefono(), entity.getTipoNegocio(), entity.getProductosSeleccionados(),
                    entity.getMensaje(), entity.getSubtotalReferencia(), entity.getEstado(), entity.getCreadaEn());
        }
    }
}
