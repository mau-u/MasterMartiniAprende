package cl.mastermartini.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = SecurityHttpIntegrationTest.TestApplication.class)
@AutoConfigureMockMvc
class SecurityHttpIntegrationTest {
    private static final String SECRET = "token-secret-for-test-longer-than-32-characters";

    @Autowired MockMvc mvc;
    @Autowired TokenService tokens;

    @Test
    void permiteRutaPublicaYProtegeLasDemasiadoPrivadas() throws Exception {
        mvc.perform(get("/api/auth/ping")).andExpect(status().isOk());
        mvc.perform(get("/secure")).andExpect(status().isUnauthorized());
        mvc.perform(get("/admin").header("Authorization", "Bearer " + tokens.issue("aprendiz@demo.cl", "APRENDIZ")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin").header("Authorization", "Bearer " + tokens.issue("admin@demo.cl", "ADMINISTRADOR")))
                .andExpect(status().isOk());
    }

    @Test
    void filtroIgnoraTokenMaloYTokenSinRol() throws Exception {
        mvc.perform(get("/secure").header("Authorization", "Bearer no-es-un-jwt"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/secure").header("Authorization", "Basic token-invalido"))
                .andExpect(status().isUnauthorized());
        String tokenSinRol = Jwts.builder().subject("persona@demo.cl")
                .issuedAt(Date.from(Instant.now())).expiration(Date.from(Instant.now().plusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8))).compact();
        mvc.perform(get("/secure").header("Authorization", "Bearer " + tokenSinRol))
                .andExpect(status().isUnauthorized());
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @Import({ApiSecurityConfiguration.class, BearerTokenFilter.class, TokenService.class, TestController.class})
    static class TestApplication { }

    @RestController
    static class TestController {
        @GetMapping("/api/auth/ping") String publicRoute() { return "ok"; }
        @GetMapping("/secure") String protectedRoute() { return "ok"; }
        @GetMapping("/admin") @PreAuthorize("hasRole('ADMINISTRADOR')")
        String adminRoute() { return "ok"; }
    }
}
