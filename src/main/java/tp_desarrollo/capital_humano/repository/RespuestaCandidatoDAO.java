package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tp_desarrollo.capital_humano.domain.RespuestaCandidato;
import tp_desarrollo.capital_humano.idclass.RespuestaCandidatoId;
import java.util.List;
import java.util.Optional;

public interface RespuestaCandidatoDAO extends JpaRepository<RespuestaCandidato, RespuestaCandidatoId> {
    List<RespuestaCandidato> findByIdCuestionario(String idCuestionario);
    List<RespuestaCandidato> findByIdCuestionarioAndNroBloque(String idCuestionario, Integer nroBloque);
    Optional<RespuestaCandidato> findByIdCuestionarioAndNroBloqueAndPregunta_IdPregunta(String idCuestionario, Integer nroBloque, String idPregunta);
}
