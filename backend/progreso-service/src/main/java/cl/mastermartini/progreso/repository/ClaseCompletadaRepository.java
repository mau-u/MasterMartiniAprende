package cl.mastermartini.progreso.repository;
import cl.mastermartini.progreso.domain.ClaseCompletadaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface ClaseCompletadaRepository extends JpaRepository<ClaseCompletadaEntity,Long> {
    List<ClaseCompletadaEntity> findByUsuarioEmailOrderByCursoIdAscNumeroClaseAsc(String email);
    List<ClaseCompletadaEntity> findByUsuarioEmailAndCursoIdOrderByNumeroClaseAsc(String email,Integer cursoId);
    Optional<ClaseCompletadaEntity> findByUsuarioEmailAndCursoIdAndNumeroClase(String email,Integer cursoId,Integer numero);
}
