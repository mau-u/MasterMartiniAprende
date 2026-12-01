package cl.mastermartini.usuarios.api;

import cl.mastermartini.usuarios.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/register")
    public UsuarioResponse registrar(@Valid @RequestBody AuthDtos.RegistroRequest request) {
        return authService.registrar(request);
    }

    @PostMapping("/login")
    public AuthDtos.AuthResponse iniciarSesion(@Valid @RequestBody AuthDtos.LoginRequest request) {
        return authService.iniciarSesion(request);
    }

    @PostMapping("/password/forgot")
    public AuthDtos.RecuperarResponse recuperar(@Valid @RequestBody AuthDtos.RecuperarRequest request) {
        return authService.solicitarRecuperacion(request.email());
    }

    @PostMapping("/password/reset")
    public AuthDtos.MensajeResponse restablecer(@Valid @RequestBody AuthDtos.RestablecerRequest request) {
        return authService.restablecerPassword(request);
    }
}
