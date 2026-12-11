package tp_desarrollo.capital_humano.service;

import tp_desarrollo.capital_humano.patrones.Observable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import tp_desarrollo.capital_humano.domain.Funcion;
import tp_desarrollo.capital_humano.dto.*;
import tp_desarrollo.capital_humano.repository.FuncionDAO;
import java.time.LocalDateTime;
import tp_desarrollo.capital_humano.enums.TipoModificacion;
import tp_desarrollo.capital_humano.patrones.EventoAuditoria;

@Service
@RequiredArgsConstructor
public class GestorFunciones extends Observable {

    private final FuncionDAO funcionDAO;

    @Transactional(readOnly = true)
    public Funcion buscarPorId(String idFuncion) throws IllegalArgumentException {
        return funcionDAO.findByIdFuncionAndEliminadoFalse(idFuncion)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe la función: " + idFuncion
                ));
    }


    @Transactional
    public Funcion guardar(FuncionDTO dto) {
        Validaciones.requeridos("Código",dto.codigo(),"Nombre",dto.nombre(),"Descripción",dto.descripcion(),"Empresa",dto.empresa());
        Funcion f = new Funcion();
        f.setCodigo(Validaciones.texto(dto.codigo(), "Código", 255));
        f.setNombre(Validaciones.texto(dto.nombre(), "Nombre", 255));
        f.setDescripcion(Validaciones.texto(dto.descripcion(), "Descripción", 255));
        f.setEmpresa(Validaciones.texto(dto.empresa(), "Empresa", 255));
        f.setFechaFinalizacion(dto.fechaFinalizacion());
        if (funcionDAO.existsByCodigoIgnoreCase(f.getCodigo()) || funcionDAO.existsByNombreIgnoreCase(f.getNombre())) throw new IllegalArgumentException("Código o nombre repetido");
        return funcionDAO.save(f);
    }
    public FuncionDTO toDTO(Funcion f) {
        return new FuncionDTO(f.getIdFuncion(), f.getNombre(), f.getEmpresa(), f.getFechaFinalizacion(), f.getDescripcion(), f.getCompetencias().stream()
                .map(fc -> new FuncionCompetenciaDTO(f.getIdFuncion(), fc.getCompetencia().getIdCompetencia(), fc.getPonderacion())).toList(), f.isEliminado(), f.getCodigo());
    }
    @Transactional(readOnly = true)
    public java.util.List<FuncionDTO> buscar(FuncionCodigoNombreEmpresaDTO filtro) {
        return funcionDAO.findByEliminadoFalse().stream().filter(
                        f -> Validaciones.contiene(f.getCodigo(), filtro.codigo()) && Validaciones.contiene(f.getNombre(), filtro.nombre()) && Validaciones.contiene(f.getEmpresa(), filtro.empresa()))
                .map(this::toDTO).toList();
    }
    
    @Transactional
    public void eliminarFuncion(String idFuncion, String consultor) {
        Funcion f = buscarPorId(idFuncion);
    
        if (funcionDAO.tieneEvaluaciones(idFuncion)) {
            throw new IllegalStateException(
                "El puesto " + f.getNombre() +
                " está siendo usado en la base de datos y no puede eliminarse"
            );
        }
    
        if (consultor == null || consultor.isBlank()) {
            throw new IllegalArgumentException(
                "Debe identificarse el consultor responsable");
        }
    
        f.setEliminado(true);
        funcionDAO.save(f);
    
        notifyObservers(new EventoAuditoria(
            "FUNCION",
            f.getIdFuncion(),
            TipoModificacion.ELIMINACION,
            f.getNombre(),
            consultor,
            LocalDateTime.now()
        ));
    }
}