package tp_desarrollo.capital_humano.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tp_desarrollo.capital_humano.domain.ResultadoCuestionario;
import tp_desarrollo.capital_humano.dto.ResultadoCuestionarioDTO;
import tp_desarrollo.capital_humano.repository.ResultadoCuestionarioDAO;

@Service
public class GestorResultadosCuestionario {
    @Autowired
    ResultadoCuestionarioDAO resultadoCuestionarioDAO;

    ResultadoCuestionarioDTO toResultadoCuestionarioDTO(ResultadoCuestionario resultadoCuestionario){
        return new ResultadoCuestionarioDTO(
                resultadoCuestionario.getCuestionario().getIdCuestionario(),
                resultadoCuestionario.getPuntajeObtenido(),
                resultadoCuestionario.getPuntajeRequerido(),
                resultadoCuestionario.getFechaHoraCalculo());
    }

}
