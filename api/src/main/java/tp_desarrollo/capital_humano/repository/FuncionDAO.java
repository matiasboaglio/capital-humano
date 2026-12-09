package tp_desarrollo.capital_humano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.Funcion;

import java.util.List;
import java.util.Optional;

@Repository
public interface FuncionDAO extends JpaRepository<Funcion,String> {
    List<Funcion> findByEliminadoFalse();
    List<Funcion> findByNombreContainingIgnoreCaseAndEliminadoFalse(String nombre);
    List<Funcion> findByDescripcionContainingIgnoreCaseAndEliminadoFalse(String descripcion);
    List<Funcion> findByEmpresaContainingIgnoreCaseAndEliminadoFalse(String empresa);
    Optional<Funcion> findByIdFuncionAndEliminadoFalse(String idFuncion);
    boolean existsByCodigoIgnoreCase(String codigo);
    boolean existsByNombreIgnoreCase(String nombre);
}
