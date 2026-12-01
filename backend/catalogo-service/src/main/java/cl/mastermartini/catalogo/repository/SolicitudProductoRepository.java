package cl.mastermartini.catalogo.repository;

import cl.mastermartini.catalogo.domain.SolicitudProductoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SolicitudProductoRepository extends JpaRepository<SolicitudProductoEntity, Long> {
    List<SolicitudProductoEntity> findTop100ByOrderByCreadaEnDesc();
}
