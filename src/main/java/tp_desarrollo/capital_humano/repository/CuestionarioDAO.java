package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.Cuestionario;
import java.util.List;
import java.util.Optional;

@Repository
public interface CuestionarioDAO extends JpaRepository<Cuestionario, String> {
    List<Cuestionario> findByEliminadoFalse();
    List<Cuestionario> findByNombreContainingIgnoreCase(String nombre);
    Optional<Cuestionario> findByIdPreguntaAndEliminadoFalse(String idCuestionario);
}
