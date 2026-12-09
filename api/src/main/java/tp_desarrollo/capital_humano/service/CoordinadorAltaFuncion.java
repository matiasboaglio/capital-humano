package tp_desarrollo.capital_humano.service;
import java.util.HashSet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import tp_desarrollo.capital_humano.dto.*;

@Service @RequiredArgsConstructor
public class CoordinadorAltaFuncion {
    private final GestorFunciones gestorFunciones;
    private final GestorCompetencias gestorCompetencias;
    /** CU09: guarda el puesto y las asociaciones en una única transacción. */
    @Transactional
    public FuncionDTO alta(FuncionDTO dto) {
        Validaciones.requeridos("Código",dto.codigo(),"Nombre",dto.nombre(),"Descripción",dto.descripcion(),"Empresa",dto.empresa(),"Competencias",dto.competencias() == null || dto.competencias().isEmpty() ? null : "OK");
        if (dto.competencias() == null || dto.competencias().isEmpty()) throw new IllegalArgumentException("Seleccione competencias");
        var ids = new HashSet<String>();
        for (var fc : dto.competencias()) {
            if (!ids.add(fc.idCompetencia())) throw new IllegalArgumentException("Competencia repetida");
            Validaciones.ponderacion(fc.ponderacion());
            gestorCompetencias.buscarPorId(fc.idCompetencia());
        }
        var funcion = gestorFunciones.guardar(dto);
        for (var fc : dto.competencias()) gestorCompetencias.guardaFuncionCompetencia(new FuncionCompetenciaDTO(funcion.getIdFuncion(), fc.idCompetencia(), fc.ponderacion()));
        return gestorFunciones.toDTO(funcion);
    }
}
