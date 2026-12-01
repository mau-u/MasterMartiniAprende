package cl.mastermartini.inscripciones.repository;
import cl.mastermartini.inscripciones.domain.InscripcionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface InscripcionRepository extends JpaRepository<InscripcionEntity,Long> {
    List<InscripcionEntity> findByUsuarioEmailOrderByCreadaEnDesc(String email);
    Optional<InscripcionEntity> findByUsuarioEmailAndCursoId(String email,Integer cursoId);
}
