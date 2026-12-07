package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.OpcionRespuesta;
import java.util.List;
import java.util.Optional;

@Repository
public interface OpcionRespuestaDAO extends JpaRepository<OpcionRespuesta, String> {
    List<OpcionRespuesta> findByEliminadoFalse();
    List<OpcionRespuesta> findByNombreContainingIgnoreCaseAndEliminadoFalse(String nombre);
    Optional<OpcionRespuesta> findByIdOpcionRespuestaAndEliminadoFalse(String idOpcionRespuesta);
}
