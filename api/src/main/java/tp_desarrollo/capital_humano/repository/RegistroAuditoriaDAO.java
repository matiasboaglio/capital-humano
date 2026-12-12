package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.RegistroAuditoria;

@Repository
public interface RegistroAuditoriaDAO extends JpaRepository<RegistroAuditoria, String> {
}
