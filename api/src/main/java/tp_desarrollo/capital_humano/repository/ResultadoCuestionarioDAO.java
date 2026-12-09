package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.ResultadoCuestionario;

@Repository
public interface ResultadoCuestionarioDAO extends JpaRepository<ResultadoCuestionario, String> {
}
