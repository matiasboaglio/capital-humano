package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Cuestionario c WHERE c.idCuestionario = :id")
    Optional<Cuestionario> bloquearPorId(@Param("id") String id);

    @Query(value = """
        SELECT id_cuestionario FROM cuestionario
        WHERE estado IN ('ACTIVO','EN_PROCESO')
        ORDER BY id_cuestionario
        """, nativeQuery = true)
    List<String> idsAbiertos();

    @Query(value = """
        SELECT q.id_cuestionario FROM cuestionario q 
            JOIN candidato c ON c.id_candidato=q.id_candidato 
                WHERE c.tipo_documento=:tipo 
                AND c.numero_documento=:numero 
                AND q.clave_cuestionario=:clave
        """, nativeQuery = true)
    Optional<String> idPorCredenciales(@Param("tipo") String tipo, @Param("numero") String numero, @Param("clave") String clave);
}
