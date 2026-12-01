package cl.mastermartini.catalogo;

import com.fasterxml.jackson.databind.ObjectMapper;
import cl.mastermartini.security.TokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes=CatalogoApplication.class) @AutoConfigureMockMvc @ActiveProfiles("test")
class CatalogoIntegrationTest {
    @Autowired MockMvc mvc; @Autowired TokenService tokens; @Autowired ObjectMapper mapper;
    @Test void instructorPuedeCrearEditarListarYRetirarUnCurso() throws Exception {
        String token=tokens.issue("instructor@demo.cl","INSTRUCTOR");
        String json=mapper.writeValueAsString(Map.of(
                "titulo", "Decoración de cupcakes", "categoria", "Pastelería",
                "descripcion", "Técnicas de manga", "nivel", "Inicial",
                "cantidadClases", 3, "imagenKey", "pasteleria"));
        String created=mvc.perform(post("/api/courses").header("Authorization","Bearer "+token)
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").exists()).andReturn().getResponse().getContentAsString();
        int id=mapper.readTree(created).get("id").asInt();
        mvc.perform(put("/api/courses/"+id).header("Authorization","Bearer "+token)
                        .contentType(MediaType.APPLICATION_JSON).content(json.replace("Inicial","Intermedio")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nivel").value("Intermedio"));
        mvc.perform(get("/api/courses").header("Authorization","Bearer "+token))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].titulo").exists());
        mvc.perform(delete("/api/courses/"+id).header("Authorization","Bearer "+token)).andExpect(status().isOk());
    }
    @Test void aprendizNoPuedeCrearCursos() throws Exception {
        mvc.perform(post("/api/courses").header("Authorization","Bearer "+tokens.issue("aprendiz@demo.cl","APRENDIZ"))
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(Map.of(
                        "titulo", "Curso de prueba", "categoria", "Pastelería",
                        "descripcion", "Curso de prueba", "nivel", "Inicial",
                        "cantidadClases", 1))))
                .andExpect(status().isForbidden());
    }
}
