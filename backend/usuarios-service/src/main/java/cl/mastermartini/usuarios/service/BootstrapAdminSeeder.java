package cl.mastermartini.usuarios.service;

import cl.mastermartini.usuarios.domain.RolUsuario;
import cl.mastermartini.usuarios.domain.UsuarioEntity;
import cl.mastermartini.usuarios.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;

/** Creates the first AWS administrator only when credentials are supplied by the host. */
@Configuration
@Profile("aws")
public class BootstrapAdminSeeder {
    @Bean
    ApplicationRunner crearAdministradorInicial(
            UsuarioRepository usuarios,
            PasswordEncoder encoder,
            @Value("${app.bootstrap-admin.email:}") String emailConfigurado,
            @Value("${app.bootstrap-admin.password:}") String password
    ) {
        return args -> {
            String email = emailConfigurado.trim().toLowerCase(Locale.ROOT);
            boolean tieneEmail = !email.isBlank();
            boolean tienePassword = !password.isBlank();

            if (!tieneEmail && !tienePassword) return;
            if (!tieneEmail || !tienePassword) {
                throw new IllegalStateException(
                        "Configura BOOTSTRAP_ADMIN_EMAIL y BOOTSTRAP_ADMIN_PASSWORD juntos.");
            }
            if (password.length() < 12 || password.length() > 72) {
                throw new IllegalStateException(
                        "BOOTSTRAP_ADMIN_PASSWORD debe tener entre 12 y 72 caracteres.");
            }

            var existente = usuarios.findByEmail(email);
            if (existente.isPresent()) {
                if (existente.get().getRol() == RolUsuario.ADMINISTRADOR) return;
                throw new IllegalStateException(
                        "El correo de bootstrap ya existe con otro rol. Usa un correo nuevo.");
            }

            usuarios.save(new UsuarioEntity(
                    "Administrador Master Martini",
                    email,
                    encoder.encode(password),
                    "Administración",
                    null,
                    null,
                    RolUsuario.ADMINISTRADOR));
        };
    }
}
