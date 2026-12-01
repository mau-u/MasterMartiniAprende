package cl.mastermartini.inscripciones;

import cl.mastermartini.security.TokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes=InscripcionesApplication.class) @AutoConfigureMockMvc @ActiveProfiles("test")
class InscripcionesIntegrationTest {
    @Autowired MockMvc mvc; @Autowired TokenService tokens;
    @Test void usuarioPuedeInscribirseConsultarYCancelar() throws Exception {
        String auth="Bearer "+tokens.issue("aprendiz@demo.cl","APRENDIZ");
        mvc.perform(post("/api/enrollments/1").header("Authorization",auth)).andExpect(status().isOk()).andExpect(jsonPath("$.cursoId").value(1));
        mvc.perform(get("/api/enrollments/me").header("Authorization",auth)).andExpect(status().isOk()).andExpect(jsonPath("$[0].cursoId").value(1));
        mvc.perform(delete("/api/enrollments/1").header("Authorization",auth)).andExpect(status().isOk());
        mvc.perform(get("/api/enrollments/me").header("Authorization",auth)).andExpect(status().isOk()).andExpect(content().json("[]"));
    }
}
