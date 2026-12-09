package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tp_desarrollo.capital_humano.domain.BloqueCuestionario;
import tp_desarrollo.capital_humano.idclass.BloqueCuestionarioId;

public interface BloqueCuestionarioDAO extends JpaRepository<BloqueCuestionario, BloqueCuestionarioId> {
    
}
