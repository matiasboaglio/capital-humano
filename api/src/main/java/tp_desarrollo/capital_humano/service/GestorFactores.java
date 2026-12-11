package tp_desarrollo.capital_humano.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tp_desarrollo.capital_humano.domain.Factor;
import tp_desarrollo.capital_humano.domain.Pregunta;
import tp_desarrollo.capital_humano.dto.FactorDTO;
import tp_desarrollo.capital_humano.patrones.Observable;
import tp_desarrollo.capital_humano.repository.FactorDAO;
import java.time.LocalDateTime;
import tp_desarrollo.capital_humano.enums.TipoModificacion;
import tp_desarrollo.capital_humano.patrones.EventoAuditoria;
import java.util.List;
import java.util.stream.Collectors;

@Service 
@RequiredArgsConstructor  
public class GestorFactores extends Observable {

    private final FactorDAO factorDAO;
    private final GestorCompetencias gestorCompetencias;

    public Factor toEntity(FactorDTO factorDTO) {

        Validaciones.requeridos("Código",factorDTO.codigo(),"Nombre",factorDTO.nombre(),"Descripción",factorDTO.descripcion(),"Competencia",factorDTO.idCompetencia());
        if (factorDTO.idFactor() != null && !factorDTO.idFactor().isBlank()) {
            throw new IllegalArgumentException("El alta de factor no admite un ID existente");
        }
        if (factorDTO.idPreguntas() != null && !factorDTO.idPreguntas().isEmpty()) {
            throw new IllegalArgumentException("Las preguntas deben crearse después de guardar el factor");
        }
        Factor factor = new Factor();

        factor.setCodigo(Validaciones.texto(factorDTO.codigo(), "Código", 255));
        factor.setNombre(Validaciones.texto(factorDTO.nombre(), "Nombre", 255));
        if (factorDAO.existsByCodigoIgnoreCase(factor.getCodigo()) || factorDAO.existsByNombreIgnoreCase(factor.getNombre())) throw new IllegalArgumentException("Código o nombre repetido");
        if (factorDTO.nroOrden() < 1 || buscarPorCompetencia(factorDTO.idCompetencia()).stream().anyMatch(f -> f.getNroOrden() == factorDTO.nroOrden())) throw new IllegalArgumentException("Orden inválido o repetido");
        factor.setDescripcion(Validaciones.texto(factorDTO.descripcion(), "Descripción", 2000));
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
                        .collect(Collectors.toSet()), factor.getCodigo(), factor.isEliminado()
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

    @Transactional(readOnly = true)
    public List<FactorDTO> listar(String idCompetencia) {
        return (idCompetencia == null || idCompetencia.isBlank() ?
                factorDAO.findByEliminadoFalse() :
                buscarPorCompetencia(idCompetencia)).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional
    public FactorDTO alta(FactorDTO dto) {
        return toDTO(guardar(dto));
    }

    @Transactional
    public void eliminarFactor(String idFactor, String consultor) {
        Factor f = buscarPorId(idFactor);

        if (consultor == null || consultor.isBlank()) {
            throw new IllegalArgumentException(
                "Debe identificarse el consultor responsable");
        }

        LocalDateTime fechaHora = LocalDateTime.now();

        for (Pregunta p : f.getPreguntas()) {
            if (!p.isEliminado()) {
                p.setEliminado(true);

                notifyObservers(new EventoAuditoria(
                    "PREGUNTA",
                    p.getIdPregunta(),
                    TipoModificacion.ELIMINACION,
                    p.getNombre(),
                    consultor,
                    fechaHora
                ));
            }
        }

        f.setEliminado(true);
        factorDAO.save(f);

        notifyObservers(new EventoAuditoria(
            "FACTOR",
            f.getIdFactor(),
            TipoModificacion.ELIMINACION,
            f.getNombre(),
            consultor,
            fechaHora
        ));
    }

}
