package tp_desarrollo.capital_humano.service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import tp_desarrollo.capital_humano.enums.TipoModificacion;
import tp_desarrollo.capital_humano.patrones.EventoAuditoria;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import tp_desarrollo.capital_humano.domain.Competencia;
import tp_desarrollo.capital_humano.domain.CompetenciaActitudinal;
import tp_desarrollo.capital_humano.domain.CompetenciaTecnica;
import tp_desarrollo.capital_humano.domain.Factor;
import tp_desarrollo.capital_humano.domain.FuncionCompetencia;
import tp_desarrollo.capital_humano.dto.CompetenciaDTO;
import tp_desarrollo.capital_humano.dto.FuncionCompetenciaDTO;
import tp_desarrollo.capital_humano.repository.CompetenciaDAO;
import tp_desarrollo.capital_humano.repository.FuncionCompetenciaDAO;
import tp_desarrollo.capital_humano.patrones.Observable;

@Service 
@RequiredArgsConstructor 
public class GestorCompetencias extends Observable {

    private final CompetenciaDAO competenciaDAO;
    private final FuncionCompetenciaDAO funcionCompetenciaDAO;
    private final GestorFunciones gestorFunciones;

    public Competencia toEntity(CompetenciaDTO dto) {
        if (dto.idCompetencia() != null && !dto.idCompetencia().isBlank()) {
            throw new IllegalArgumentException("El alta de competencia no admite un ID existente");
        }
        if (dto.idFactores() != null && !dto.idFactores().isEmpty()) {
            throw new IllegalArgumentException("Los factores deben crearse después de guardar la competencia");
        }
        if (dto.tipo() == null || dto.detalles() == null) {
            throw new IllegalArgumentException("El tipo y los detalles son obligatorios");
        }
        
        Competencia competencia = switch (dto.tipo()) {
            case "TECNICA" -> {
                CompetenciaTecnica tecnica = new CompetenciaTecnica();
                tecnica.setTecnologia(dto.detalles());
                yield tecnica;
            }
            case "ACTITUDINAL" -> {
                CompetenciaActitudinal actitudinal = new CompetenciaActitudinal();
                actitudinal.setComportamiento(dto.detalles());
                yield actitudinal;
            }
            default -> throw new IllegalArgumentException(
                "Tipo de competencia inválido: " + dto.tipo()
            );
        };

        competencia.setCodigo(Validaciones.texto(dto.codigo(),"Código",255));
        competencia.setNombre(Validaciones.texto(dto.nombre(),"Nombre",255));
        competencia.setDescripcion(dto.descripcion());
        competencia.setEliminado(false);

        // Construir las asociaciones sin recuperar una competencia aún no persistida.
        if (dto.funciones() != null) {
            Set<String> idFunciones = new HashSet<>();
            Set<FuncionCompetencia> funciones = dto.funciones()
                .stream()
                .map(fcDTO -> {
                    if (!idFunciones.add(fcDTO.idFuncion())) {
                        throw new IllegalArgumentException("Función repetida: " + fcDTO.idFuncion());
                    }
                    return toEntityFuncionCompetencia(fcDTO, competencia);
                })
                .collect(Collectors.toCollection(HashSet::new));
            competencia.setFunciones(funciones);
        }

        return competencia;
    }

    public CompetenciaDTO toDTO(Competencia competencia) {

        String tipo;
        String detalles;

        switch ((Competencia) Hibernate.unproxy(competencia)) {
            case CompetenciaTecnica tecnica -> {
                tipo = "TECNICA";
                detalles = tecnica.getTecnologia();
            }
            case CompetenciaActitudinal actitudinal -> {
                tipo = "ACTITUDINAL";
                detalles = actitudinal.getComportamiento();
            }
            default -> throw new IllegalArgumentException("Tipo de competencia desconocido");
        }

        Set<String> idFactores = competencia.getFactores()
                .stream()
                .map(Factor::getIdFactor)
                .collect(Collectors.toSet());
        Set<FuncionCompetenciaDTO> funciones =
            competencia.getFunciones()
                .stream()
                .map(this::toDTOFuncionCompetencia)
                .collect(Collectors.toSet());

        return new CompetenciaDTO(
            competencia.getIdCompetencia(),
            competencia.getNombre(),
            competencia.getDescripcion(),
            idFactores,
            funciones,
            tipo,
            detalles,
            competencia.isEliminado(),
            competencia.getCodigo()
        );
    }

    public FuncionCompetencia toEntityFuncionCompetencia(FuncionCompetenciaDTO dto, Competencia competencia) {

        if (competencia == null) {
            throw new IllegalArgumentException("La competencia es obligatoria");
        }
        if (dto.idCompetencia() != null && !dto.idCompetencia().isBlank()
                && !dto.idCompetencia().equals(competencia.getIdCompetencia())) {
            throw new IllegalArgumentException("La asociación corresponde a otra competencia");
        }
        FuncionCompetencia funcionCompetencia = new FuncionCompetencia();

        funcionCompetencia.setFuncion(
            gestorFunciones.buscarPorId(dto.idFuncion())
        );

        funcionCompetencia.setCompetencia(competencia);
        funcionCompetencia.setPonderacion(dto.ponderacion());

        return funcionCompetencia;
    }

    public FuncionCompetenciaDTO toDTOFuncionCompetencia(FuncionCompetencia fc) {
        return new FuncionCompetenciaDTO(
            fc.getFuncion().getIdFuncion(),
            fc.getCompetencia().getIdCompetencia(),
            fc.getPonderacion()
        );
    }
    
    @Transactional
    public FuncionCompetencia guardaFuncionCompetencia(FuncionCompetenciaDTO fcdto) throws IllegalArgumentException {

        Competencia competencia = buscarPorId(fcdto.idCompetencia());
        FuncionCompetencia fc = toEntityFuncionCompetencia(fcdto, competencia);

        FuncionCompetencia guardada = funcionCompetenciaDAO.save(fc);
        competencia.getFunciones().add(guardada);
        guardada.getFuncion().getCompetencias().add(guardada);
        return guardada;
    }


    @Transactional
    public Competencia guardarCompetencia(CompetenciaDTO dto){
        Competencia c = toEntity(dto);
    
        if(competenciaDAO.existsByCodigoIgnoreCase(c.getCodigo())){
            throw new IllegalArgumentException("El código de competencia ya existe");
        }
    
        if(competenciaDAO.existsByNombreIgnoreCase(c.getNombre())){
            throw new IllegalArgumentException("El nombre de competencia ya existe");
        }
    
        return competenciaDAO.save(c);
    }

    @Transactional(readOnly = true)
    public CompetenciaDTO buscarCompetenciaDTO(String idCompetencia) throws IllegalArgumentException {
        return toDTO(buscarPorId(idCompetencia));
    }

    @Transactional(readOnly = true)
    public Competencia buscarPorId(String idCompetencia) throws IllegalArgumentException {
        return competenciaDAO.findByIdCompetenciaAndEliminadoFalse(idCompetencia)
            .orElseThrow(() -> new IllegalArgumentException(
                "No existe la competencia: " + idCompetencia
            ));
    }

    @Transactional(readOnly = true)
    public java.util.List<CompetenciaDTO> listar() {
        return competenciaDAO.findByEliminadoFalse().stream().map(this::toDTO).toList();
    }

    @Transactional
    public CompetenciaDTO alta(CompetenciaDTO dto) {
        return toDTO(guardarCompetencia(dto));
    }

    @Transactional
    public void eliminarCompetencia(String idCompetencia, String consultor) {
        Competencia c = buscarPorId(idCompetencia);

        if (!c.getFactores().isEmpty() || !c.getFunciones().isEmpty()) {
            throw new IllegalStateException(
                "La competencia " + c.getNombre() +
                " está siendo usada en la base de datos y no puede eliminarse"
            );
        }

        if (consultor == null || consultor.isBlank()) {
            throw new IllegalArgumentException(
                "Debe identificarse el consultor responsable");
        }

        c.setEliminado(true);
        competenciaDAO.save(c);

        notifyObservers(new EventoAuditoria(
            "COMPETENCIA",
            c.getIdCompetencia(),
            TipoModificacion.ELIMINACION,
            c.getNombre(),
            consultor,
            LocalDateTime.now()
        ));
    }
}
