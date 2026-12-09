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
    List<Candidato> findByNombreContainingIgnoreCaseAndEliminadoFalse(String nombre);
    List<Candidato> findByApellidoContainingIgnoreCaseAndEliminadoFalse(String apellido);
    List<Candidato> findByNombreContainingIgnoreCaseAndApellidoContainingIgnoreCaseAndEliminadoFalse(String nombre, String apellido);
    Optional<Candidato> findByidCandidatoAndEliminadoFalse(String idCandidato);
    @Query("""
        SELECT c FROM Candidato c
        WHERE c.eliminado = false
        AND (:nombre IS NULL OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
        AND (:apellido IS NULL OR LOWER(c.apellido) LIKE LOWER(CONCAT('%', :apellido, '%')))
        AND (:nroCandidato IS NULL OR c.numeroDocumento = :nroCandidato)
    """)
    List<Candidato> buscarCandidatos(
            @Param("nombre") String nombre,
            @Param("apellido") String apellido,
            @Param("nroCandidato") String nroCandidato
    );

    Optional<Candidato> findByNroCandidato(String nroCandidato);
}
