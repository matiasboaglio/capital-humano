package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.ResultadoCuestionario;
import java.util.List;
import java.util.Optional;

@Repository
public interface ResultadoCuestionarioDAO extends JpaRepository<ResultadoCuestionario, String> {
    List<ResultadoCuestionario> findByEliminadoFalse();
    List<ResultadoCuestionario> findByNombreContainingIgnoreCase(String nombre);
    Optional<ResultadoCuestionario> findByIdPreguntaAndEliminadoFalse(String idResultadoCuestionario);
}
