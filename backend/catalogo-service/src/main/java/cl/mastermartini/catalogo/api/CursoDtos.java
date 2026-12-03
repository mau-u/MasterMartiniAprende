package cl.mastermartini.catalogo.api;

import cl.mastermartini.catalogo.domain.CursoEntity;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public final class CursoDtos {
    private CursoDtos() { }
    public record CursoRequest(@NotBlank @Size(max = 120) String titulo,
                               @NotBlank @Size(max = 80) String categoria,
                               @NotBlank @Size(max = 1000) String descripcion,
                               @NotBlank @Size(max = 40) String nivel,
                               @Min(1) int cantidadClases,
                               @Size(max = 80) String imagenKey,
                               @Size(max = 20) List<@Valid ClaseCurso> clases) {
        public CursoRequest(String titulo, String categoria, String descripcion, String nivel,
                            int cantidadClases, String imagenKey) {
            this(titulo, categoria, descripcion, nivel, cantidadClases, imagenKey, List.of());
        }
    }

    public record ClaseCurso(@NotBlank @Size(max = 120) String titulo,
                             @NotBlank @Size(max = 600) String descripcion,
                             @Min(1) @Max(300) int duracionMinutos,
                             @Size(max = 30) List<@NotBlank @Size(max = 180) String> materiales,
                             @Size(max = 30) List<@NotBlank @Size(max = 180) String> ingredientes,
                             @Size(max = 300) String rendimiento,
                             @NotEmpty @Size(max = 30) List<@NotBlank @Size(max = 600) String> pasos,
                             @Size(max = 20) List<@NotBlank @Size(max = 300) String> consejos) { }

    public record CursoResponse(Integer id, String titulo, String categoria, String descripcion,
                                String nivel, int cantidadClases, String imagenKey, String instructorEmail,
                                List<ClaseCurso> clases) {
        public static CursoResponse desde(CursoEntity curso, ObjectMapper mapper) {
            List<ClaseCurso> clases = List.of();
            if (curso.getClasesJson() != null && !curso.getClasesJson().isBlank()) {
                try {
                    clases = mapper.readValue(curso.getClasesJson(), new TypeReference<>() { });
                } catch (Exception error) {
                    throw new IllegalStateException("No se pudo leer el contenido de las clases del curso.", error);
                }
            }
            return new CursoResponse(curso.getId(), curso.getTitulo(), curso.getCategoria(),
                    curso.getDescripcion(), curso.getNivel(), curso.getCantidadClases(),
                    curso.getImagenKey(), curso.getInstructorEmail(), clases);
        }
    }
}
