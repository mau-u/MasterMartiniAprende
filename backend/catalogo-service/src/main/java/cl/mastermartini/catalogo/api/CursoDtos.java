package cl.mastermartini.catalogo.api;

import cl.mastermartini.catalogo.domain.CursoEntity;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class CursoDtos {
    private CursoDtos() { }
    public record CursoRequest(@NotBlank @Size(max = 120) String titulo,
                               @NotBlank @Size(max = 80) String categoria,
                               @NotBlank @Size(max = 1000) String descripcion,
                               @NotBlank @Size(max = 40) String nivel,
                               @Min(1) int cantidadClases,
                               @Size(max = 80) String imagenKey) { }
    public record CursoResponse(Integer id, String titulo, String categoria, String descripcion,
                                String nivel, int cantidadClases, String imagenKey, String instructorEmail) {
        public static CursoResponse desde(CursoEntity curso) {
            return new CursoResponse(curso.getId(), curso.getTitulo(), curso.getCategoria(),
                    curso.getDescripcion(), curso.getNivel(), curso.getCantidadClases(),
                    curso.getImagenKey(), curso.getInstructorEmail());
        }
    }
}
