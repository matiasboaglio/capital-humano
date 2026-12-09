package tp_desarrollo.capital_humano.service;

import java.math.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tp_desarrollo.capital_humano.domain.*;
import tp_desarrollo.capital_humano.dto.ResultadoCuestionarioDTO;
import tp_desarrollo.capital_humano.repository.ResultadoCuestionarioDAO;

@Service
@RequiredArgsConstructor
public class GestorResultadosCuestionario {

    private final ResultadoCuestionarioDAO resultadoCuestionarioDAO;
    
    public ResultadoCuestionarioDTO toResultadoCuestionarioDTO(ResultadoCuestionario r) {
        return r == null ? null : new ResultadoCuestionarioDTO(r.getCuestionario().getIdCuestionario(), r.getPuntajeObtenido(), r.getPuntajeRequerido(), r.getFechaHoraCalculo());
    }

    /** CU26: promedio de las dos preguntas por factor, luego promedio de factores por competencia. */
    public ResultadoCuestionario calcular(Cuestionario c, List<RespuestaCandidato> respuestas) {

        if (respuestas.isEmpty())
            throw new IllegalArgumentException("No existen respuestas");
        
        var porCompetencia = respuestas
            .stream()
            .collect(Collectors.groupingBy(RespuestaCandidato::getIdCompetenciaModelo));

        BigDecimal total = BigDecimal.ZERO, requerido = BigDecimal.ZERO;
        boolean cumple = true;
        StringBuilder detalle = new StringBuilder();
        
        for (var competencia : porCompetencia.entrySet()) {
            
            var porFactor = competencia
                .getValue()
                .stream()
                .collect(Collectors.groupingBy(RespuestaCandidato::getIdFactorModelo));
            
            BigDecimal suma = BigDecimal.ZERO;
            
            for (var factor : porFactor.entrySet()) {
                if (factor.getValue().size() != 2)
                    throw new IllegalStateException("Cada factor requiere dos respuestas");
                
                BigDecimal valor = factor
                    .getValue()
                    .stream()
                    .map(r -> ModeloPregunta.puntaje(r, r.getRespuesta().getIdOpcionRespuesta()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(2));

                suma = suma.add(valor);
                detalle.append("FACTOR;")
                    .append(factor.getKey())
                    .append(';')
                    .append(valor)
                    .append('\n');
            }

            BigDecimal valor = suma.divide(BigDecimal.valueOf(porFactor.size()), 8, RoundingMode.HALF_UP);
            BigDecimal minimo = competencia.getValue().getFirst().getMinimoModelo();
            
            cumple &= suma.compareTo(minimo.multiply(BigDecimal.valueOf(porFactor.size()))) >= 0;
            total = total.add(valor);
            requerido = requerido.add(minimo);

            detalle.append("COMPETENCIA;")
                .append(competencia.getKey())
                .append(';')
                .append(valor)
                .append(';')
                .append(minimo)
                .append('\n');
        }

        ResultadoCuestionario r = new ResultadoCuestionario();
        r.setCuestionario(c);
        r.setPuntajeObtenido(total);
        r.setPuntajeRequerido(requerido);
        r.setFechaHoraCalculo(LocalDateTime.now());
        r.setCumpleMinimos(cumple);
        r.setDetallePuntajes(detalle.toString());

        return r;
    }
    public ResultadoCuestionario guardar(ResultadoCuestionario r) {
        return resultadoCuestionarioDAO.save(r);
    }
}
