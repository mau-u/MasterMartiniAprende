package cl.mastermartini.resultados;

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

@SpringBootTest(classes=ResultadosApplication.class) @AutoConfigureMockMvc @ActiveProfiles("test")
class ResultadosIntegrationTest {
    @Autowired MockMvc mvc; @Autowired TokenService tokens;
    @Test void guardaConsultaYEliminaMetadatosDelResultado() throws Exception {
        String auth="Bearer "+tokens.issue("aprendiz@demo.cl","APRENDIZ");
        String created=mvc.perform(post("/api/results").header("Authorization",auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"cursoId\":1,\"nota\":\"Mi torta final\",\"fotoGuardadaEnDispositivo\":true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.fotoGuardadaEnDispositivo").value(true))
                .andReturn().getResponse().getContentAsString();
        long id=new com.fasterxml.jackson.databind.ObjectMapper().readTree(created).get("id").asLong();
        mvc.perform(get("/api/results/me").header("Authorization",auth)).andExpect(status().isOk()).andExpect(jsonPath("$[0].cursoId").value(1));
        mvc.perform(delete("/api/results/"+id).header("Authorization",auth)).andExpect(status().isOk());
    }
}
