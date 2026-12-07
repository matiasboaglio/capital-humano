package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.Consultor;
import tp_desarrollo.capital_humano.domain.Funcion;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConsultorDAO extends JpaRepository<Consultor,String> {
    List<Consultor> findByEliminadoFalse();
    List<Consultor> findByNombreContainingIgnoreCase(String nombre);
    Optional<Consultor> findByIdConsultorAndEliminadoFalse(String idConsultor);
}
