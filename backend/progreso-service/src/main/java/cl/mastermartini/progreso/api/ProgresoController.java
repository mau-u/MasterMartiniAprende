package cl.mastermartini.progreso.api;
import cl.mastermartini.progreso.domain.ClaseCompletadaEntity;
import cl.mastermartini.progreso.repository.ClaseCompletadaRepository;
import cl.mastermartini.security.CurrentUser;
import jakarta.validation.constraints.Min;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;
@RestController @RequestMapping("/api/progress")
@PreAuthorize("hasAnyRole('APRENDIZ','EMPRENDEDOR')")
public class ProgresoController {
    private final ClaseCompletadaRepository repository;
    public ProgresoController(ClaseCompletadaRepository repository){this.repository=repository;}
    @GetMapping("/me")
    public List<ClaseResponse> miProgreso(){return repository.findByUsuarioEmailOrderByCursoIdAscNumeroClaseAsc(CurrentUser.email()).stream().map(ClaseResponse::from).toList();}
    @GetMapping("/{cursoId}")
    public List<ClaseResponse> progresoCurso(@PathVariable Integer cursoId){return repository.findByUsuarioEmailAndCursoIdOrderByNumeroClaseAsc(CurrentUser.email(),cursoId).stream().map(ClaseResponse::from).toList();}
    @PutMapping("/{cursoId}/lessons/{numero}") @Transactional
    public List<ClaseResponse> marcar(@PathVariable Integer cursoId,@PathVariable @Min(1) Integer numero,@RequestBody CompletarRequest request){
        String email=CurrentUser.email();
        var existente=repository.findByUsuarioEmailAndCursoIdAndNumeroClase(email,cursoId,numero);
        if(request.completada()) existente.orElseGet(()->repository.save(new ClaseCompletadaEntity(email,cursoId,numero)));
        else existente.ifPresent(repository::delete);
        return progresoCurso(cursoId);
    }
    public record CompletarRequest(boolean completada){}
    public record ClaseResponse(Integer cursoId,Integer numeroClase,Instant completadaEn){
        static ClaseResponse from(ClaseCompletadaEntity e){return new ClaseResponse(e.getCursoId(),e.getNumeroClase(),e.getCompletadaEn());}
    }
}
