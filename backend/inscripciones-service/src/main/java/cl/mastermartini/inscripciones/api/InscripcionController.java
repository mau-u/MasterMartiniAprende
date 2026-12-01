package cl.mastermartini.inscripciones.api;
import cl.mastermartini.inscripciones.domain.InscripcionEntity;
import cl.mastermartini.inscripciones.repository.InscripcionRepository;
import cl.mastermartini.security.CurrentUser;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;
@RestController @RequestMapping("/api/enrollments")
public class InscripcionController {
    private final InscripcionRepository repository;
    public InscripcionController(InscripcionRepository repository){this.repository=repository;}
    @GetMapping("/me") @PreAuthorize("hasAnyRole('APRENDIZ','EMPRENDEDOR')")
    public List<InscripcionResponse> misInscripciones(){
        return repository.findByUsuarioEmailOrderByCreadaEnDesc(CurrentUser.email()).stream().map(InscripcionResponse::from).toList();
    }
    @PostMapping("/{cursoId}") @PreAuthorize("hasAnyRole('APRENDIZ','EMPRENDEDOR')")
    public InscripcionResponse inscribir(@PathVariable Integer cursoId){
        String email=CurrentUser.email();
        InscripcionEntity entity=repository.findByUsuarioEmailAndCursoId(email,cursoId)
                .orElseGet(()->repository.save(new InscripcionEntity(email,cursoId)));
        return InscripcionResponse.from(entity);
    }
    @DeleteMapping("/{cursoId}") @PreAuthorize("hasAnyRole('APRENDIZ','EMPRENDEDOR')")
    public void cancelar(@PathVariable Integer cursoId){
        repository.findByUsuarioEmailAndCursoId(CurrentUser.email(),cursoId).ifPresent(repository::delete);
    }
    public record InscripcionResponse(Long id,Integer cursoId,Instant creadaEn){
        static InscripcionResponse from(InscripcionEntity entity){return new InscripcionResponse(entity.getId(),entity.getCursoId(),entity.getCreadaEn());}
    }
}
