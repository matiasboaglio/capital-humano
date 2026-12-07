package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.RegistroAuditoria;
import java.util.List;
import java.util.Optional;

@Repository
public interface RegistroAuditoriaDAO extends JpaRepository<RegistroAuditoria, String> {
    List<RegistroAuditoria> findByEliminadoFalse();
    List<RegistroAuditoria> findByNombreContainingIgnoreCase(String nombre);
    Optional<RegistroAuditoria> findByIdPreguntaAndEliminadoFalse(String idRegistroAuditoria);
}
