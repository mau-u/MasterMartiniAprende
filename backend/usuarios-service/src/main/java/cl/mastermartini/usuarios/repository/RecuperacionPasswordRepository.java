package cl.mastermartini.usuarios.repository;

import cl.mastermartini.usuarios.domain.RecuperacionPasswordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecuperacionPasswordRepository extends JpaRepository<RecuperacionPasswordEntity, Long> {
    List<RecuperacionPasswordEntity> findByEmailAndUsadoFalseOrderByVenceEnDesc(String email);
}
