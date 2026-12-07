package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.Cuestionario;
import tp_desarrollo.capital_humano.enums.TipoDocumento;

import java.util.List;
import java.util.Optional;

@Repository
public interface CuestionarioDAO extends JpaRepository<Cuestionario, String> {
    List<Cuestionario> findByIdEvaluacion(String idEvaluacion);
    List<Cuestionario> findByFuncion_IdFuncion(String idFuncion);
    Optional<Cuestionario> findByClaveCuestionario(String claveCuestionario);
    List<Cuestionario> findByCandidato_IdCandidato(String idCandidato);
    List<Cuestionario> findByCandidato_TipoDocumentoAndCandidato_NumeroDocumento(
            TipoDocumento tipoDocumento, String numeroDocumento);
}
