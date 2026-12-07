package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.Competencia;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompetenciaDAO extends JpaRepository<Competencia,String> {
    List<Competencia> findByEliminadoFalse();
    List<Competencia> findByNombreContainingIgnoreCase(String nombre);
    Optional<Competencia> findByIdCompetenciaAndEliminadoFalse(String idCompetencia);
}
