package cl.mastermartini.usuarios.api;

import cl.mastermartini.usuarios.domain.RolUsuario;
import cl.mastermartini.usuarios.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class UsuarioController {
    private final AuthService authService;
    public UsuarioController(AuthService authService) { this.authService = authService; }

    @GetMapping("/api/users/me")
    public UsuarioResponse miPerfil() { return authService.miPerfil(); }

    @PutMapping("/api/users/me")
    public UsuarioResponse actualizarPerfil(@Valid @RequestBody AuthDtos.PerfilRequest request) {
        return authService.actualizarPerfil(request);
    }

    @GetMapping("/api/admin/users")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<UsuarioResponse> listar() { return authService.listarUsuarios(); }

    @PatchMapping("/api/admin/users/{id}/role")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public UsuarioResponse cambiarRol(@PathVariable Long id, @RequestBody AuthDtos.CambiarRolRequest request) {
        return authService.cambiarRol(id, request.rol());
    }

    @DeleteMapping("/api/admin/users/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void eliminar(@PathVariable Long id) { authService.eliminarUsuario(id); }
}
