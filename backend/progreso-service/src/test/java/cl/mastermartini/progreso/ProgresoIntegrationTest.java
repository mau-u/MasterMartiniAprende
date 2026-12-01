package cl.mastermartini.progreso;

import cl.mastermartini.security.TokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes=ProgresoApplication.class) @AutoConfigureMockMvc @ActiveProfiles("test")
class ProgresoIntegrationTest {
    @Autowired MockMvc mvc; @Autowired TokenService tokens;
    @Test void marcarYDesmarcarClasePersisteElEstado() throws Exception {
        String auth="Bearer "+tokens.issue("emprendedor@demo.cl","EMPRENDEDOR");
        mvc.perform(put("/api/progress/1/lessons/2").header("Authorization",auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"completada\":true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].numeroClase").value(2));
        mvc.perform(put("/api/progress/1/lessons/2").header("Authorization",auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"completada\":false}"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
    }
}
