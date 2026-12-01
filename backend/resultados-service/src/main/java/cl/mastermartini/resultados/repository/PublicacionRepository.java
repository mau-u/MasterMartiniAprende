package cl.mastermartini.resultados.repository;

import cl.mastermartini.resultados.domain.PublicacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PublicacionRepository extends JpaRepository<PublicacionEntity, Long> {
    List<PublicacionEntity> findTop50ByOrderByCreadaEnDesc();
}
