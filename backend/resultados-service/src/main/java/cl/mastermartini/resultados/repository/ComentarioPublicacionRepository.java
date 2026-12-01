package cl.mastermartini.resultados.repository;

import cl.mastermartini.resultados.domain.ComentarioPublicacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ComentarioPublicacionRepository extends JpaRepository<ComentarioPublicacionEntity, Long> {
    List<ComentarioPublicacionEntity> findByPublicacionIdOrderByCreadoEnAsc(Long publicacionId);
    void deleteByPublicacionId(Long publicacionId);
}
