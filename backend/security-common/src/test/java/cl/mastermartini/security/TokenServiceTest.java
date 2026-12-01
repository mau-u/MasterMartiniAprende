package cl.mastermartini.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.WeakKeyException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceTest {
    private static final String SECRET = "token-secret-for-test-longer-than-32-characters";

    @AfterEach
    void limpiarContexto() { SecurityContextHolder.clearContext(); }

    @Test
    void tokenEmitidoConservaCorreoYRrol() {
        TokenService service = new TokenService(SECRET, 120);
        var claims = service.verify(service.issue("persona@demo.cl", "APRENDIZ"));
        assertEquals("persona@demo.cl", claims.getSubject());
        assertEquals("APRENDIZ", claims.get("role", String.class));
        assertNotNull(claims.getExpiration());
    }

    @Test
    void tokenAlteradoSeRechaza() {
        TokenService service = new TokenService(SECRET, 120);
        String token = service.issue("persona@demo.cl", "APRENDIZ");
        assertThrows(JwtException.class, () -> service.verify(token + "x"));
    }

    @Test
    void rechazaSecretoDemasiadoCorto() {
        assertThrows(WeakKeyException.class, () -> new TokenService("corto", 120));
    }

    @Test
    void currentUserObtieneIdentidadYAutoridad() {
        var auth = new TestingAuthenticationToken("admin@demo.cl", null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR")));
        SecurityContextHolder.getContext().setAuthentication(auth);
        assertEquals("admin@demo.cl", CurrentUser.email());
        assertTrue(CurrentUser.hasRole("ADMINISTRADOR"));
        assertFalse(CurrentUser.hasRole("APRENDIZ"));
    }

    @Test
    void currentUserSinAutenticacionNoTieneEmailNiRol() {
        assertThrows(IllegalStateException.class, CurrentUser::email);
        assertFalse(CurrentUser.hasRole("ADMINISTRADOR"));
    }
}
