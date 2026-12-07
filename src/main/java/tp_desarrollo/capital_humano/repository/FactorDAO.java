package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.Factor;
import java.util.List;
import java.util.Optional;

@Repository
public interface FactorDAO extends JpaRepository<Factor,String> {
    List<Factor> findByEliminadoFalse();
    List<Factor> findByNombreContainingIgnoreCaseAndEliminadoFalse(String nombre);
    List<Factor> FindByDescripcionContainingIgnoreCaseAndEliminadoFalse(String descripcion);
    Optional<Factor> findByIdFactorAndEliminadoFalse(String idFactor);
    List<Factor> findByCompetencia_IdCompetenciaAndEliminadoFalseOrderByNroOrdenAsc(String idCompetencia);
}
