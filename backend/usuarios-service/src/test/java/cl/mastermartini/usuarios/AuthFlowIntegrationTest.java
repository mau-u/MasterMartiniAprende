package cl.mastermartini.usuarios;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import cl.mastermartini.security.TokenService;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = UsuariosApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthFlowIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired TokenService tokens;

    @Test
    void registroLoginYPerfilUsanDatosDelServidor() throws Exception {
        String email = "alumna-" + System.nanoTime() + "@demo.cl";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Alumna Demo","email":"%s","password":"Prueba123!","tipoNegocio":"Pastelería","rol":"APRENDIZ"}
                                """.formatted(email)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value(email));

        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("email", email, "password", "Prueba123!"))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String token = mapper.readTree(body).get("token").asText();

        mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("APRENDIZ"));
        mvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void recuperacionCambiaLaClaveConCodigoTemporal() throws Exception {
        String email = "recuperar-" + System.nanoTime() + "@demo.cl";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Cuenta Demo","email":"%s","password":"Prueba123!","tipoNegocio":"Panadería","rol":"EMPRENDEDOR"}
                                """.formatted(email)))
                .andExpect(status().isOk());
        String response = mvc.perform(post("/api/auth/password/forgot").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("email", email))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String code = mapper.readTree(response).get("codigoDesarrollo").asText();
        mvc.perform(post("/api/auth/password/reset").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("email", email, "codigo", code,
                                "nuevaPassword", "NuevaClave123!"))))
                .andExpect(status().isOk());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("email", email, "password", "NuevaClave123!"))))
                .andExpect(status().isOk());
    }

    @Test
    void validaRegistroDuplicadoYProtegeRolesPrivilegiados() throws Exception {
        String email = "duplicada-" + System.nanoTime() + "@demo.cl";
        String registro = """
                {"nombre":"Cuenta Demo","email":"%s","password":"Prueba123!","tipoNegocio":"Panadería","rol":"APRENDIZ"}
                """.formatted(email);
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(registro))
                .andExpect(status().isOk());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(registro))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nombre":"Cuenta Demo","email":"admin-publico-%s@demo.cl","password":"Prueba123!","tipoNegocio":"Panadería","rol":"ADMINISTRADOR"}
                        """.formatted(System.nanoTime())))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("email", email, "password", "ClaveIncorrecta123!"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void administradorGestionaRolesYPerfilSeActualiza() throws Exception {
        String email = "perfil-" + System.nanoTime() + "@demo.cl";
        String created = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Perfil Demo","email":"%s","password":"Prueba123!","tipoNegocio":"Pastelería","rol":"EMPRENDEDOR"}
                                """.formatted(email)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        long userId = mapper.readTree(created).get("id").asLong();
        String userToken = "Bearer " + tokens.issue(email, "EMPRENDEDOR");

        mvc.perform(put("/api/users/me").header("Authorization", userToken)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"nombre":"  Nuevo Nombre  ","tipoNegocio":"  Chocolatería  ","tamanioNegocio":"Pequeño","intereses":"Chocolate"}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Nuevo Nombre"))
                .andExpect(jsonPath("$.tipoNegocio").value("Chocolatería"));

        String adminToken = "Bearer " + tokens.issue("admin@demo.cl", "ADMINISTRADOR");
        mvc.perform(get("/api/admin/users").header("Authorization", adminToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$[?(@.id == " + userId + ")]").exists());
        mvc.perform(patch("/api/admin/users/" + userId + "/role").header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rol\":\"INSTRUCTOR\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("INSTRUCTOR"));
        mvc.perform(delete("/api/admin/users/" + userId).header("Authorization", adminToken))
                .andExpect(status().isOk());
        mvc.perform(delete("/api/admin/users/999999").header("Authorization", adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void recuperacionNoRevelaCuentasYRechazaCodigosInvalidos() throws Exception {
        String email = "no-existe-" + System.nanoTime() + "@demo.cl";
        String recovery = mvc.perform(post("/api/auth/password/forgot").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("email", email))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertTrue(mapper.readTree(recovery).get("codigoDesarrollo").isNull());

        mvc.perform(post("/api/auth/password/reset").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("email", email,
                                "codigo", "000000", "nuevaPassword", "NuevaClave123!"))))
                .andExpect(status().isBadRequest());
    }
}
