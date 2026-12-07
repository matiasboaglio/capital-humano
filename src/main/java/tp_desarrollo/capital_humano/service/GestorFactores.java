package tp_desarrollo.capital_humano.service;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import tp_desarrollo.capital_humano.domain.Factor;
import tp_desarrollo.capital_humano.domain.Pregunta;
import tp_desarrollo.capital_humano.dto.FactorDTO;
import tp_desarrollo.capital_humano.repository.FactorDAO;
import tp_desarrollo.capital_humano.patrones.Observable;

@Service 
@RequiredArgsConstructor  
public class GestorFactores extends Observable {

    private final FactorDAO factorDAO;
    private final GestorCompetencias gestorCompetencias;

    public Factor toEntity(FactorDTO factorDTO) {

        if (factorDTO.idFactor() != null && !factorDTO.idFactor().isBlank()) {
            throw new IllegalArgumentException("El alta de factor no admite un ID existente");
        }
        if (factorDTO.idPreguntas() != null && !factorDTO.idPreguntas().isEmpty()) {
            throw new IllegalArgumentException("Las preguntas deben crearse después de guardar el factor");
        }
        Factor factor = new Factor();
        
        factor.setNombre(factorDTO.nombre());
        factor.setDescripcion(factorDTO.descripcion());
        factor.setNroOrden(factorDTO.nroOrden());
        factor.setEliminado(false);
        factor.setCompetencia(gestorCompetencias.buscarPorId(factorDTO.idCompetencia()));
        
        return factor;
    }

    public FactorDTO toDTO(Factor factor) {
        
        return new FactorDTO(
            factor.getIdFactor(),
            factor.getNombre(),
            factor.getDescripcion(),
            factor.getNroOrden(),
            factor.getCompetencia().getIdCompetencia(),
            factor.getCompetencia().getNombre(),
            factor.getPreguntas()
                .stream()
                .map(Pregunta::getIdPregunta)
                .collect(Collectors.toSet())
        );
    }

    @Transactional(readOnly = true)
    public Factor buscarPorId(String idFactor) throws IllegalArgumentException {
        return factorDAO.findByIdFactorAndEliminadoFalse(idFactor)
            .orElseThrow(() -> new IllegalArgumentException(
                "No existe el factor: " + idFactor
            ));
    }

    @Transactional(readOnly = true)
    public List<Factor> buscarPorCompetencia(String idCompetencia) {
        return factorDAO.findByCompetencia_IdCompetenciaAndEliminadoFalseOrderByNroOrdenAsc(idCompetencia);
    }

    @Transactional(readOnly = true)
    public FactorDTO buscarFactorDTO(String idFactor) {
        return toDTO(buscarPorId(idFactor));
    }

    @Transactional
    public Factor guardar(FactorDTO dto) {
        return guardar(toEntity(dto));
    }

    @Transactional
    public Factor guardar(Factor factor) {
        return factorDAO.save(factor);
    }
}
