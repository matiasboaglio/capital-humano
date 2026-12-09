package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.RegistroAuditoria;
import tp_desarrollo.capital_humano.enums.TipoModificacion;
import java.util.List;

@Repository
public interface RegistroAuditoriaDAO extends JpaRepository<RegistroAuditoria, String> {
    List<RegistroAuditoria> findByIdEntidadAfectada(String idEntidadAfectada);
    List<RegistroAuditoria> findByConsultor_IdConsultor(String idConsultor);
    List<RegistroAuditoria> findByDescripcion(TipoModificacion descripcion);
}
