package tp_desarrollo.capital_humano.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.Pregunta;

@Repository
public interface PreguntaDAO extends JpaRepository<Pregunta, String> {
    
    List<Pregunta> findByEliminadoFalse();

    List<Pregunta> findByNombreContainingIgnoreCase(String nombre);

    List<Pregunta> findByFactor_IdFactor(String idFactor);

    List<Pregunta> findByFactor_IdFactorAndEliminadoFalse(String idFactor);

    Optional<Pregunta> findByIdPreguntaAndEliminadoFalse(String idPregunta);
}