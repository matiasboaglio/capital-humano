package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.OpcionRespuesta;
import java.util.List;
import java.util.Optional;

@Repository
public interface OpcionRespuestaDAO extends JpaRepository<OpcionRespuesta, String> {
    List<OpcionRespuesta> findByEliminadoFalse();
    List<OpcionRespuesta> findByNombreContainingIgnoreCaseAndEliminadoFalse(String nombre);
    Optional<OpcionRespuesta> findByIdOpcionRespuestaAndEliminadoFalse(String idOpcionRespuesta);
    
    @Query(value = """
        SELECT * FROM opcion_respuesta
        WHERE id_pregunta IS NULL AND eliminado = false
        """, nativeQuery = true)
    List<OpcionRespuesta> buscarOpcionesDisponibles();

    @Query(value = """
        SELECT * FROM opcion_respuesta
        WHERE id_opcion_respuesta = :id
        AND id_pregunta IS NULL AND eliminado = false
        FOR UPDATE
        """, nativeQuery = true)
    Optional<OpcionRespuesta> buscarDisponiblePorId(@Param("id") String id);

    boolean existsByNombreIgnoreCase(String nombre);
}
