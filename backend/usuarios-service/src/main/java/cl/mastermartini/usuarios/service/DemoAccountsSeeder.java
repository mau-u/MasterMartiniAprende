package cl.mastermartini.usuarios.service;

import cl.mastermartini.usuarios.domain.RolUsuario;
import cl.mastermartini.usuarios.domain.UsuarioEntity;
import cl.mastermartini.usuarios.repository.UsuarioRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("local")
public class DemoAccountsSeeder {
    @Bean
    ApplicationRunner crearCuentasDemo(UsuarioRepository usuarios, PasswordEncoder encoder) {
        return args -> {
            crearSiFalta(usuarios, encoder, "Ana Aprendiz", "aprendiz@demo.cl", "APRENDIZ");
            crearSiFalta(usuarios, encoder, "Emilia Emprendedora", "emprendedor@demo.cl", "EMPRENDEDOR");
            crearSiFalta(usuarios, encoder, "Ignacio Instructor", "instructor@demo.cl", "INSTRUCTOR");
            crearSiFalta(usuarios, encoder, "Alejandra Admin", "admin@demo.cl", "ADMINISTRADOR");
        };
    }

    private void crearSiFalta(UsuarioRepository usuarios, PasswordEncoder encoder,
                              String nombre, String email, String rol) {
        if (!usuarios.existsByEmail(email)) {
            usuarios.save(new UsuarioEntity(nombre, email, encoder.encode("Demo1234!"),
                    "Pastelería", "Emprendimiento pequeño", "Pastelería, recetas",
                    RolUsuario.valueOf(rol)));
        }
    }
}
