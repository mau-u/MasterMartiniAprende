package cl.mastermartini.usuarios.service;

import cl.mastermartini.security.CurrentUser;
import cl.mastermartini.security.TokenService;
import cl.mastermartini.usuarios.api.AuthDtos;
import cl.mastermartini.usuarios.api.UsuarioResponse;
import cl.mastermartini.usuarios.domain.RecuperacionPasswordEntity;
import cl.mastermartini.usuarios.domain.RolUsuario;
import cl.mastermartini.usuarios.domain.UsuarioEntity;
import cl.mastermartini.usuarios.repository.RecuperacionPasswordRepository;
import cl.mastermartini.usuarios.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
public class AuthService {
    private final UsuarioRepository usuarios;
    private final RecuperacionPasswordRepository recuperaciones;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final boolean exponerCodigoDesarrollo;
    private final SecureRandom random = new SecureRandom();

    public AuthService(UsuarioRepository usuarios,
                       RecuperacionPasswordRepository recuperaciones,
                       PasswordEncoder passwordEncoder,
                       TokenService tokenService,
                       @Value("${app.password-reset.expose-code:false}") boolean exponerCodigoDesarrollo) {
        this.usuarios = usuarios;
        this.recuperaciones = recuperaciones;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.exponerCodigoDesarrollo = exponerCodigoDesarrollo;
    }

    @Transactional
    public UsuarioResponse registrar(AuthDtos.RegistroRequest request) {
        String email = normalizarEmail(request.email());
        if (usuarios.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este correo ya está registrado.");
        }
        RolUsuario rol = request.rol() == null ? RolUsuario.EMPRENDEDOR : request.rol();
        if (rol != RolUsuario.APRENDIZ && rol != RolUsuario.EMPRENDEDOR) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "El registro público solo permite las cuentas aprendiz o emprendedor.");
        }
        UsuarioEntity nuevo = new UsuarioEntity(
                request.nombre().trim(), email, passwordEncoder.encode(request.password()),
                request.tipoNegocio().trim(), limpiar(request.tamanioNegocio()),
                limpiar(request.intereses()), rol);
        return UsuarioResponse.desde(usuarios.save(nuevo));
    }

    @Transactional(readOnly = true)
    public AuthDtos.AuthResponse iniciarSesion(AuthDtos.LoginRequest request) {
        String email = normalizarEmail(request.email());
        UsuarioEntity usuario = usuarios.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos."));
        if (!passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos.");
        }
        return new AuthDtos.AuthResponse(tokenService.issue(email, usuario.getRol().name()),
                UsuarioResponse.desde(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse miPerfil() {
        return UsuarioResponse.desde(buscarUsuario(CurrentUser.email()));
    }

    @Transactional
    public UsuarioResponse actualizarPerfil(AuthDtos.PerfilRequest request) {
        UsuarioEntity usuario = buscarUsuario(CurrentUser.email());
        usuario.actualizarPerfil(request.nombre().trim(), request.tipoNegocio().trim(),
                limpiar(request.tamanioNegocio()), limpiar(request.intereses()));
        return UsuarioResponse.desde(usuarios.save(usuario));
    }

    @Transactional
    public AuthDtos.RecuperarResponse solicitarRecuperacion(String emailIngresado) {
        String email = normalizarEmail(emailIngresado);
        String mensaje = "Si el correo está registrado, se generó un código de recuperación.";
        UsuarioEntity usuario = usuarios.findByEmail(email).orElse(null);
        if (usuario == null) return new AuthDtos.RecuperarResponse(mensaje, null);

        String codigo = String.format(Locale.ROOT, "%06d", random.nextInt(1_000_000));
        recuperaciones.save(new RecuperacionPasswordEntity(
                email, passwordEncoder.encode(codigo), Instant.now().plusSeconds(900)));
        return new AuthDtos.RecuperarResponse(mensaje, exponerCodigoDesarrollo ? codigo : null);
    }

    @Transactional
    public AuthDtos.MensajeResponse restablecerPassword(AuthDtos.RestablecerRequest request) {
        String email = normalizarEmail(request.email());
        List<RecuperacionPasswordEntity> codigos = recuperaciones
                .findByEmailAndUsadoFalseOrderByVenceEnDesc(email);
        RecuperacionPasswordEntity valido = codigos.stream()
                .filter(c -> c.getVenceEn().isAfter(Instant.now()))
                .filter(c -> passwordEncoder.matches(request.codigo(), c.getCodigoHash()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "El código no es válido o ya venció."));
        UsuarioEntity usuario = buscarUsuario(email);
        usuario.actualizarPassword(passwordEncoder.encode(request.nuevaPassword()));
        usuarios.save(usuario);
        valido.marcarUsado();
        recuperaciones.save(valido);
        return new AuthDtos.MensajeResponse("La contraseña se actualizó correctamente.");
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarUsuarios() {
        return usuarios.findAll().stream().map(UsuarioResponse::desde).toList();
    }

    @Transactional
    public UsuarioResponse cambiarRol(Long id, RolUsuario rol) {
        if (rol == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona un rol.");
        UsuarioEntity usuario = usuarios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe ese usuario."));
        usuario.actualizarRol(rol);
        return UsuarioResponse.desde(usuarios.save(usuario));
    }

    @Transactional
    public void eliminarUsuario(Long id) {
        if (!usuarios.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe ese usuario.");
        usuarios.deleteById(id);
    }

    public static String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private UsuarioEntity buscarUsuario(String email) {
        return usuarios.findByEmail(normalizarEmail(email))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el usuario."));
    }

    private static String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
