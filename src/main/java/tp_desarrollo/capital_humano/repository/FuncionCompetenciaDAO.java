package tp_desarrollo.capital_humano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tp_desarrollo.capital_humano.domain.FuncionCompetencia;
import tp_desarrollo.capital_humano.idclass.FuncionCompetenciaId;

@Repository
public interface FuncionCompetenciaDAO extends JpaRepository<FuncionCompetencia, FuncionCompetenciaId> {
    List<FuncionCompetencia> findByFuncion_IdFuncion(String idFuncion);
    List<FuncionCompetencia> findByCompetencia_IdCompetencia(String idCompetencia);
}