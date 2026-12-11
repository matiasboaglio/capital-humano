package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.Candidato;
import java.util.List;
import java.util.Optional;

@Repository
public interface CandidatoDAO extends JpaRepository<Candidato, String> {
    List<Candidato> findByEliminadoFalse();
    Optional<Candidato> findByidCandidatoAndEliminadoFalse(String idCandidato);
    Optional<Candidato> findByNroCandidato(String nroCandidato);
}
