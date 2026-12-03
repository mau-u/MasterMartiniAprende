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
import java.util.List;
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
                "cantidadClases", 1, "imagenKey", "pasteleria",
                "clases", List.of(Map.of(
                        "titulo", "Cupcakes de vainilla",
                        "descripcion", "Prepara y hornea cupcakes de vainilla.",
                        "duracionMinutos", 35,
                        "materiales", List.of("Molde para cupcakes", "Batidor"),
                        "ingredientes", List.of("Harina", "Huevos", "Azúcar"),
                        "rendimiento", "12 unidades",
                        "pasos", List.of("Precalentar el horno.", "Mezclar los ingredientes.", "Hornear por 20 minutos."),
                        "consejos", List.of("No abrir el horno durante la cocción.")))));
        String created=mvc.perform(post("/api/courses").header("Authorization","Bearer "+token)
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.cantidadClases").value(1))
                .andExpect(jsonPath("$.clases[0].pasos[0]").value("Precalentar el horno."))
                .andReturn().getResponse().getContentAsString();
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
