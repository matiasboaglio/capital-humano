package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.Cuestionario;
import java.util.List;

@Repository
public interface CuestionarioDAO extends JpaRepository<Cuestionario, String> {
    List<Cuestionario> findByIdEvaluacion(String idEvaluacion);
    List<Cuestionario> findByFuncion_IdFuncion(String idFuncion);
}
