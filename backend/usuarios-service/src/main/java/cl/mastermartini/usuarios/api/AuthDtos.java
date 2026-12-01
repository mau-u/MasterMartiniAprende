package cl.mastermartini.usuarios.api;

import cl.mastermartini.usuarios.domain.RolUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() { }

    public record RegistroRequest(
            @NotBlank @Size(min = 2, max = 100) String nombre,
            @NotBlank @Email @Size(max = 160) String email,
            @NotBlank @Size(min = 8, max = 72) String password,
            @NotBlank @Size(max = 100) String tipoNegocio,
            @Size(max = 80) String tamanioNegocio,
            @Size(max = 250) String intereses,
            RolUsuario rol
    ) { }

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) { }
    public record PerfilRequest(@NotBlank @Size(min = 2, max = 100) String nombre,
                                @NotBlank @Size(max = 100) String tipoNegocio,
                                @Size(max = 80) String tamanioNegocio,
                                @Size(max = 250) String intereses) { }
    public record RecuperarRequest(@NotBlank @Email String email) { }
    public record RestablecerRequest(@NotBlank @Email String email,
                                     @NotBlank @Size(min = 6, max = 6) String codigo,
                                     @NotBlank @Size(min = 8, max = 72) String nuevaPassword) { }
    public record CambiarRolRequest(RolUsuario rol) { }
    public record AuthResponse(String token, UsuarioResponse usuario) { }
    public record RecuperarResponse(String mensaje, String codigoDesarrollo) { }
    public record MensajeResponse(String mensaje) { }
}
