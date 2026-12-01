package cl.mastermartini.catalogo.repository;

import cl.mastermartini.catalogo.domain.CursoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CursoRepository extends JpaRepository<CursoEntity, Integer> {
    List<CursoEntity> findByActivoTrueOrderByIdAsc();
    boolean existsByTitulo(String titulo);
}
