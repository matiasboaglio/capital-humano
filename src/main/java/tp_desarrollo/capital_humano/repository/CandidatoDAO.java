package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.Candidato;
import java.util.List;
import java.util.Optional;

@Repository
public interface CandidatoDAO extends JpaRepository<Candidato, String> {
    List<Candidato> findByEliminadoFalse();
    List<Candidato> findByNombreContainingIgnoreCaseAndEliminadoFalse(String nombre);
    List<Candidato> findByApellidoContainingIgnoreCaseAndEliminadoFalse(String apellido);
    List<Candidato> findByNombreContainingIgnoreCaseAndApellidoContainingIgnoreCaseAndEliminadoFalse(String nombre, String apellido);
    Optional<Candidato> findByIdCandidatoAndEliminadoFalse(String idCandidato);
}
