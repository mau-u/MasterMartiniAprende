package cl.mastermartini.resultados.repository;

import cl.mastermartini.resultados.domain.MeGustaPublicacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeGustaPublicacionRepository extends JpaRepository<MeGustaPublicacionEntity, Long> {
    long countByPublicacionId(Long publicacionId);
    boolean existsByPublicacionIdAndUsuarioEmail(Long publicacionId, String usuarioEmail);
    void deleteByPublicacionIdAndUsuarioEmail(Long publicacionId, String usuarioEmail);
    void deleteByPublicacionId(Long publicacionId);
}
