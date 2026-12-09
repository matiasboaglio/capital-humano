package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.Competencia;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompetenciaDAO extends JpaRepository<Competencia,String> {
    List<Competencia> findByEliminadoFalse();
    List<Competencia> findByNombreContainingIgnoreCaseAndEliminadoFalse(String nombre);
    List<Competencia> findByDescripcionContainingIgnoreCaseAndEliminadoFalse(String descripcion);
    Optional<Competencia> findByIdCompetenciaAndEliminadoFalse(String idCompetencia);
    boolean existsByCodigoIgnoreCase(String codigo);
    boolean existsByNombreIgnoreCase(String nombre);
}
