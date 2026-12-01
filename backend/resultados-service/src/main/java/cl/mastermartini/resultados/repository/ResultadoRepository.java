package cl.mastermartini.resultados.repository;
import cl.mastermartini.resultados.domain.ResultadoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface ResultadoRepository extends JpaRepository<ResultadoEntity,Long> {
    List<ResultadoEntity> findByUsuarioEmailOrderByCreadoEnDesc(String email);
    Optional<ResultadoEntity> findByIdAndUsuarioEmail(Long id,String email);
}
