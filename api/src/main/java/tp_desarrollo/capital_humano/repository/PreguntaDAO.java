package tp_desarrollo.capital_humano.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.Pregunta;

@Repository
public interface PreguntaDAO extends JpaRepository<Pregunta, String> {
    
    List<Pregunta> findByEliminadoFalse();

    List<Pregunta> findByNombreContainingIgnoreCase(String nombre);

    List<Pregunta> findByNombreContainingIgnoreCaseAndEliminadoFalse(String nombre);

    List<Pregunta> findByFactor_IdFactor(String idFactor);

    List<Pregunta> findByFactor_IdFactorAndEliminadoFalse(String idFactor);

    Optional<Pregunta> findByIdPreguntaAndEliminadoFalse(String idPregunta);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
        UPDATE Pregunta p
        SET p.eliminado = true
        WHERE p.idPregunta = :idPregunta
        AND p.eliminado = false
        """)
    int eliminarLogicamente(@Param("idPregunta") String idPregunta);

    @Query("SELECT COUNT(r) > 0 FROM RespuestaCandidato r WHERE r.pregunta.idPregunta = :id")
    boolean estaEnCuestionario(@Param("id") String id);
}
